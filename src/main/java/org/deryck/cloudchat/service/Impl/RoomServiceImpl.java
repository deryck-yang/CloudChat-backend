package org.deryck.cloudchat.service.Impl;

import com.alibaba.fastjson.JSON;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.http.websocketx.BinaryWebSocketFrame;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import org.deryck.cloudchat.custom_exception.BusinessException;
import org.deryck.cloudchat.dao.BedsDao;
import org.deryck.cloudchat.dto.ClientPlayer;
import org.deryck.cloudchat.dto.ServerPlayer;
import org.deryck.cloudchat.dto.Room;
import org.deryck.cloudchat.entity.Bed;
import org.deryck.cloudchat.pojo.Response;
import org.deryck.cloudchat.service.PlayerService;
import org.deryck.cloudchat.service.RoomService;
import org.deryck.cloudchat.until.CodeType;
import org.deryck.cloudchat.until.RedisUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Time;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 使用有序集合实现
 * score的最大值为房主
 * */

@Service
public class RoomServiceImpl implements RoomService {

    public final Logger logger = LoggerFactory.getLogger(RoomServiceImpl.class);// 日志

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private CodeType codeType;
    @Autowired
    private BedsDao bedsDao;

    public final Map<String, Room> roomMap = new ConcurrentHashMap<>();// 房间列表<房间名，channelGroup>
    public final AtomicInteger roomCount = new AtomicInteger(0);// 当前房间数量
    public final AtomicInteger maxRoomCount = new AtomicInteger(16);// 最大房间数量

    // 客户端会话信息，只有在用户进入房间后才有
    public final Map<String, ClientPlayer> clientPlayerMap = new ConcurrentHashMap<>();

    @Autowired
    private PlayerService playerService;

    /**
     * 创建房间
     * @param room_name: 房间名
     * @return boolean
     */
    @Override
    public boolean createRoom(String room_name, Integer max_player_num, ServerPlayer serverPlayer) throws BusinessException {
        // 新建一个有序集合，key为"cloudchat:room:"+room_name，且将nickname添加进集合中默认为房主，房主的score值为1，其他为0
        // 在内存中创建房间名和channelGroup的映射
        roomMap.put(room_name,new Room(room_name,max_player_num,roomCount.getAndIncrement()));// 房间数+1

        logger.info("房间"+room_name+"创建，当前房间数量："+roomCount);

        // 将房主加入房间
        this.addMember(room_name, serverPlayer,1);

        return true;
    }

    /**
     * 删除房间
     * @param room_name: 房间凭证
     * @return boolean
     */
    @Override
    public boolean removeRoom(String room_name) {
        // 删除房间中所有成员的session信息
        Set<String> open_ids = redisUtil.getSortedSetRange("cloudchat:room:" + room_name, 0, -1).stream().map(Object::toString).collect(Collectors.toSet());
        for (String open_id : open_ids) {
            ServerPlayer serverPlayer = playerService.getPlayer(open_id);
            serverPlayer.setRoom_name(null);
            playerService.updatePlayer(open_id,playerService.getPlayer(open_id));

            // 检查是否在睡觉，如果在，则将床位置空
            Integer bedId = this.getClientPlayer(serverPlayer.getOpenId()).getBedId();
            if(bedId != null){
                bedsDao.setBedEmpty(bedId);
            }
            // 删除房间中该用户的客户端会话信息
            clientPlayerMap.remove(open_id);
        }
        // 将该房间中的所有成员踢出
        redisUtil.deleteKey("cloudchat:room:"+room_name);
        // 删除房间名与channelGroup的映射
        roomMap.remove(room_name);
        // 房间数-1
        roomCount.decrementAndGet();

        logger.info("房间"+room_name+"删除！当前房间数量："+roomCount);
        return true;
    }

    /**
     * 加入房间
     * @param room_name: 房间名
     * @param serverPlayer: 玩家信息
     * @param score: 房间中该玩家的分数
     * @return boolean
     */
    @Override
    public boolean addMember(String room_name, ServerPlayer serverPlayer, Integer score) throws BusinessException {
        // 将channel加入channelGroup
        roomMap.get(room_name).add(serverPlayer.getCtx().channel());
        // 成员session_id存入redis的房间集合中
        redisUtil.addToSortedSet("cloudchat:room:"+room_name, serverPlayer.getOpenId(),score);
        // 记录该用户的房间号
        serverPlayer.setRoom_name(room_name);
        playerService.updatePlayer(serverPlayer.getOpenId(), serverPlayer);
        // 为玩家创建客户端会话信息
        this.clientPlayerMap.put(serverPlayer.getOpenId(),new ClientPlayer(serverPlayer.getOpenId(),serverPlayer.getNickname(),serverPlayer.getGender(),0,0,null));

        logger.info(serverPlayer.getNickname()+"加入房间"+room_name+"，房间状态:"+roomMap);
        return true;
    }

    /**
     * 离开房间
     * 是否是房主，如果是则删除房间
     * @param room_name: 房间凭证
     * @param serverPlayer: 玩家信息
     */
    @Override
    public boolean removeMember(String room_name, ServerPlayer serverPlayer) {
        // 是否是房主，如果是则删除房间
        String roomOwner = this.getRoomOwner(room_name);// 获取房间的房主
        if (roomOwner == null){
            logger.warn("房间"+room_name+"不存在！");
            
            return false;
        }

        if (roomOwner.equals(serverPlayer.getOpenId())){
            // 是房主，删除房间
            // 发送消息到房间内所有用户
            this.sendMsgOnRoom(this.getRoom(room_name), new Response(codeType.getServerMsg_deleteRoom(), "房主离开房间", null));
            // 删除房间
            this.removeRoom(room_name);

            logger.info("房主"+ serverPlayer.getNickname()+"离开房间"+room_name+",服务器房间状态:"+roomMap);

        }else {
            // 不是房主，离开房间
            // 发送消息到房间内所有用户
            // 发送用户退出信息
            this.sendMsgOnRoom(this.getRoom(room_name), new Response(codeType.getServerMsg_deleteMember(), "有用户离开房间", serverPlayer.getOpenId()));
            // 发送床位变更信息
            this.sendMsgOnRoom(this.getRoom(room_name), new Response(codeType.getServerMsg_wakeUp(), "有用户睡醒了,该玩家退出房间", clientPlayerMap.get(serverPlayer.getOpenId())));

            // 清除房间中该用户的channel
            roomMap.get(room_name).remove(serverPlayer.getCtx().channel());
            // 房间里清除该用户记录
            redisUtil.removeFromSortedSet("cloudchat:room:"+room_name, serverPlayer.getOpenId());
            // 删除该用户的session中的房间记录和身份
            serverPlayer.setRoom_name(null);
            playerService.updatePlayer(serverPlayer.getOpenId(), serverPlayer);

            // 检查是否在睡觉，如果在，则将床位置空
            Integer bedId = this.getClientPlayer(serverPlayer.getOpenId()).getBedId();
            if(bedId != null){
                bedsDao.setBedEmpty(bedId);
            }

            logger.info("成员"+ serverPlayer.getNickname()+"离开房间"+room_name+",服务器房间状态:"+roomMap);
            // 删除客户端会话信息
            clientPlayerMap.remove(serverPlayer.getOpenId());
        }

        return true;
    }

    @Override
    public boolean isExistRoom(String room_code) {
        // 某房间是否存在
        return redisUtil.hasKey("cloudchat:room:" + room_code);
    }

    @Override
    public String getRoomOwner(String room_name) {
        // 获取某房间的房主(有序集合中score为1的元素)
        Set<Object> sortedSetByScore = redisUtil.getSortedSetByScore("cloudchat:room:" + room_name, 1, 1);
        // 检查集合是否为空
        logger.info("获取房间"+room_name+"的房主："+sortedSetByScore);
        if (sortedSetByScore == null || sortedSetByScore.isEmpty()) {
            return null; // 或者返回null
        }
        return sortedSetByScore.iterator().next().toString();// 迭代器返回一个对象
    }

    @Override
    public boolean isMemberInRoom(String openId, String room_name) {
        // 某用户是否已经加入某个房间
        return redisUtil.isSortedSetMember("cloudchat:room:" + room_name, openId);
    }

    // 获取房间列表，key是房间名，value是房间中的用户
    @Override
    public Map<String,Set<String>> getRoomList() {
        HashMap<String, Set<String>> map = new HashMap<>();
        this.roomMap.forEach((room_name,channelGroup)->{
            Set<Object> sortedSetByScore = redisUtil.getSortedSetByScore("cloudchat:room:" + room_name, 0, 1);
            map.put(room_name,sortedSetByScore.stream().map(Object::toString).collect(Collectors.toSet()));// 转为set
        });
        return map;

    }

    @Override
    public Set<String> getRoomMembersOpenId(String room_name) {
        Set<Object> sortedSetByScore = redisUtil.getSortedSetByScore("cloudchat:room:" + room_name, 0, 1);
        return sortedSetByScore.stream().map(Object::toString).collect(Collectors.toSet());
    }

    /**
     * 根据房间名返回房间人员
     * */
    @Override
    public Set<ServerPlayer> getRoomMembersInfo(String room_name) {

        // 查找内存中房间名是否存在
        if (this.roomMap.containsKey(room_name)) {
            // 存在，则从redis中获取房间中的人员
            Set<String> open_ids = redisUtil.getSortedSetRange("cloudchat:room:" + room_name, 0, -1).stream().map(Object::toString).collect(Collectors.toSet());
            // 遍历session_id，获取用户信息
            logger.info("房间"+room_name+"的成员："+open_ids);
            return open_ids.stream().map(session_id -> playerService.getPlayer(session_id)).collect(Collectors.toSet());

        }
        return null;

    }

    /**
     * 获取房间中客户端信息，用于客户端显示
     * */
    @Override
    public Set<ClientPlayer> getRoomClientMembersInfo(String room_name) {

        Set<ClientPlayer> set = new HashSet<>();
        // 查找内存中房间名是否存在
        if (this.roomMap.containsKey(room_name)) {
            // 存在，则从redis中获取房间中的人员openId
            Set<String> open_ids = redisUtil.getSortedSetRange("cloudchat:room:" + room_name, 0, -1).stream().map(Object::toString).collect(Collectors.toSet());
            // 遍历session_id，获取用户信息
            open_ids.forEach(open_id->{
                ClientPlayer clientPlayer = clientPlayerMap.get(open_id);
                if (clientPlayer != null){
                    set.add(clientPlayer);
                }
            });
            return set;
        }
        return null;
    }

    @Override
    public Integer getRoomMemberCount(String room_name) {
        // 查找内存中房间名是否存在
        if (this.roomMap.containsKey(room_name)) {
            // 存在，则从redis中获取房间中的人员
            return redisUtil.getSortedSetSize("cloudchat:room:" + room_name).intValue();

        }
        return null;
    }

    @Override
    public Room getRoom(String room_name) {
        return roomMap.get(room_name);
    }


    /**
     * 群组消息
     * */
    @Override
    public void sendMsgOnRoom(Room room, Object msg) {

        room.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(msg)));

    }

    @Override
    public void sendMsgOnRoomBytes(Room room, BinaryWebSocketFrame msg){
        room.writeAndFlush(msg);
    }

    @Override
    public List<Bed> getRoomBeds(String type) {

        return bedsDao.getAll();
    }

    @Override
    public void setBedNoEmpty(Integer bedId, String playerOpenId) {
        bedsDao.setBedNoEmpty(bedId, playerOpenId);
    }

    @Override
    public void setBedEmpty(Integer bedId) {
        bedsDao.setBedEmpty(bedId);
    }

    @Override
    public void updateClientPlayer(String openId, ClientPlayer clientPlayer) {
        clientPlayerMap.put(openId, clientPlayer);

    }

    @Override
    public ClientPlayer getClientPlayer(String openId) {
        return clientPlayerMap.get(openId);
    }
}
