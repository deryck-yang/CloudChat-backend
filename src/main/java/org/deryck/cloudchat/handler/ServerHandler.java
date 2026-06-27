package org.deryck.cloudchat.handler;

import com.alibaba.fastjson.JSON;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.util.concurrent.GlobalEventExecutor;
import org.deryck.cloudchat.custom_exception.BusinessException;
import org.deryck.cloudchat.dto.ClientPlayer;
import org.deryck.cloudchat.dto.Room;
import org.deryck.cloudchat.dto.ServerPlayer;
import org.deryck.cloudchat.entity.Bed;
import org.deryck.cloudchat.pojo.Request;
import org.deryck.cloudchat.pojo.Response;
import org.deryck.cloudchat.service.PlayerService;
import org.deryck.cloudchat.service.RoomService;
import org.deryck.cloudchat.until.CodeType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Set;

import static org.deryck.cloudchat.Server.serverChannelGroup;

/**
 * 处理TextWebSocketFrame的入站适配器
 */

public class ServerHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {
    // 日志
    private final Logger logger = LoggerFactory.getLogger(ServerHandler.class);


    private final CodeType codeType;

    private final PlayerService playerService;

    private final RoomService roomService;

    public ServerHandler(CodeType codeType, PlayerService playerService, RoomService roomService) {

        this.codeType = codeType;
        this.playerService = playerService;
        this.roomService = roomService;
    }

    // 监听客户端连接建立
    @Override
    public void handlerAdded(ChannelHandlerContext ctx){
        logger.info("新连接加入"+ctx.channel().remoteAddress());
        serverChannelGroup.add(ctx.channel());// 添加到服务器连接人员列表
    }
    // 监听客户端连接断开
    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) {
        logger.info("有连接断开"+ctx.channel().remoteAddress());
        String openId = playerService.getOpenIdBySessionId(ctx.channel().remoteAddress().toString());
        if(openId == null){
            logger.warn("openId == null");
            return;
        }
        ServerPlayer serverPlayer = playerService.getPlayer(openId);
        if (serverPlayer == null){
            logger.warn("player == null");
            return;
        }

        String nickname = serverPlayer.getNickname();
        String room_name = serverPlayer.getRoom_name();

        try {
            if (room_name == null){
                logger.warn(nickname+"未加入任何房间");
            }else {
                // 检查是否是房主，如果是则删除房间
                roomService.removeMember(room_name, serverPlayer);
            }

        } finally {
            // 删除用户会话信息
            playerService.deletePlayer(openId);
        }

        serverChannelGroup.remove(ctx.channel());// 删除服务器连接人员列表
        // 广播给连接上服务器的所有人员
        serverChannelGroup.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(new Response(codeType.getGet_server_members_count(), "获取服务器内当前人数", playerService.getServerMembers()))));

    }
    // 监听异常
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {

        if (cause instanceof BusinessException businessException){
            logger.warn("监听到业务异常:"+businessException.getTips());
            // 将异常信息写回客户端
            ctx.channel().writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(new Response(codeType.getError(), businessException.getTips()))));

        }else {
            logger.warn("监听到异常:"+cause.getMessage());
            ctx.channel().writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(new Response(codeType.getError(), cause.getMessage()))));

        }
    }


    // 监听客户端发送消息
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame textWebSocketFrame) throws Exception {
        // 解析请求
        Request request = JSON.parseObject(textWebSocketFrame.text(), Request.class);
        // 获取请求参数
        Integer req_code = request.getCode();
        String tips = request.getTips();
        String openId = request.getOpenId();
        Object data = request.getData();
        String sessionId = ctx.channel().remoteAddress().toString();


//        logger.info("收到客户端消息:"+request);

        if (req_code.equals(codeType.getHeart_beat())){
            // TODO:心跳检测
            ctx.channel().writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(new Response(codeType.getHeart_beat(), "pong"))));
        } else if (req_code.equals(codeType.getInit_session())) {
            // TODO:创建用户会话信息
            ServerPlayer serverPlayer_ = JSON.parseObject(data.toString(), ServerPlayer.class);

            playerService.createPlayer(serverPlayer_.getOpenId(),new ServerPlayer(serverPlayer_.getOpenId(), ctx, serverPlayer_.getNickname(), serverPlayer_.getRoles(), serverPlayer_.getGender(),null));

        }else if (req_code.equals(codeType.getCreate_room())) {
            // TODO:创建新房间
            // 异常检测：是否已存在房间中
            if (roomService.isMemberInRoom(openId, (String)data)){
                throw new BusinessException("您已经存在于房间中！");
            }
            // 异常检测：房间是否已经存在
            if (roomService.isExistRoom((String)data)){
                throw new BusinessException("房间名已存在，请更换！");
            }
            if (playerService.getPlayer(openId)==null){
                throw new BusinessException("player == null!");
            }
            // 建立房间
            roomService.createRoom((String)data,12,playerService.getPlayer(openId));
            // 广播给连接上服务器的所有人员
            serverChannelGroup.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(new Response(codeType.getGet_room_list(), "获取房间列表", roomService.getRoomList()))));

        } else if (req_code.equals(codeType.getDelete_room())){
            // TODO:删除房间

            // 异常检测：房间是否已经存在
            if (!roomService.isExistRoom((String)data)){
                throw new BusinessException("房间不存在！");
            }
            // 异常检测：是否是房主
            if (!roomService.getRoomOwner((String)data).equals(openId)){
                throw new BusinessException("您不是房主，无法删除房间！");
            }
            // 删除房间
            roomService.removeRoom((String)data);
            // 广播给连接上服务器的所有人员
            serverChannelGroup.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(new Response(codeType.getGet_room_list(), "获取房间列表", roomService.getRoomList()))));
        }else if (req_code.equals(codeType.getJoin_room())){
            // TODO:加入房间
            // 异常检测：
            // 1.房间是否存在。
            if (!roomService.isExistRoom((String)data)){
                throw new BusinessException("房间不存在，请检查房间号！");
            }
            // 2.该用户是否已经加入其他房间
            String room_name_ = playerService.getPlayer(openId).getRoom_name();
            if (room_name_ != null){
                throw new BusinessException("您已加入房间！请勿重复加入！");
            }

            roomService.addMember((String)data, playerService.getPlayer(openId),0);
            // 发送消息到房间内所有用户
            roomService.sendMsgOnRoom(roomService.getRoom((String)data), new Response(codeType.getServerMsg_addMember(), "有新玩家加入", new ClientPlayer(openId, playerService.getPlayer(openId).getNickname(), playerService.getPlayer(openId).getGender(), 187, 0,null)));
            // 广播给连接上服务器的所有人员
            serverChannelGroup.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(new Response(codeType.getGet_room_list(), "获取房间列表", roomService.getRoomList()))));
        } else if (req_code.equals(codeType.getLeave_room())){
            // TODO:离开房间
            // 异常检测：
            // 1.房间是否存在。
            if (!roomService.isExistRoom((String)data)){
                throw new BusinessException("房间不存在，请检查房间号！");
            }
            // 2.该用户是否加入该房间
            String room_name_ = playerService.getPlayer(openId).getRoom_name();

            if (!data.equals(room_name_)){
                throw new BusinessException("您未加入该房间，请先加入！");
            }

            roomService.removeMember((String)data, playerService.getPlayer(openId));
            // 广播给连接上服务器的所有人员
            serverChannelGroup.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(new Response(codeType.getGet_room_list(), "获取房间列表", roomService.getRoomList()))));
        }else if (req_code.equals(codeType.getGet_room_list())){
            // TODO:获取房间列表
            ctx.channel().writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(new Response(codeType.getGet_room_list(), "获取房间列表", roomService.getRoomList()))));

        } else if (req_code.equals(codeType.getGet_room_members())) {
            // TODO:获取房间内当前人员所有信息
            Set<ClientPlayer> roomClientMembersInfo = roomService.getRoomClientMembersInfo((String) data);

            ctx.channel().writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(new Response(codeType.getGet_room_members(), "获取房间内当前人员所有信息", roomClientMembersInfo))));

        } else if (req_code.equals(codeType.getSend_chat_msg())) {
            // TODO:发送聊天信息
            Room room = roomService.getRoom(playerService.getPlayer(openId).getRoom_name());
            roomService.sendMsgOnRoom(room, new Response(codeType.getServerMsg_updateMemberMsg(), "玩家聊天信息",openId,data));
        } else if (req_code.equals(codeType.getGet_beds())) {
            // TODO:获取房间所有床信息
            List<Bed> beds = roomService.getRoomBeds("normal");
            ctx.channel().writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(new Response(codeType.getGet_beds(), "获取房间所有床信息", beds))));
        } else if (req_code.equals(codeType.getGo_to_sleep())) {
            // TODO:玩家入睡
            // 更新客户端的玩家信息
            ClientPlayer clientPlayer = roomService.getClientPlayer(openId);
            clientPlayer.setBedId((Integer)data);
            roomService.updateClientPlayer(openId, clientPlayer);
            // 更新床位信息
            roomService.setBedNoEmpty((Integer)data,openId);
            // 发送给房间内所有用户
            roomService.sendMsgOnRoom(roomService.getRoom(playerService.getPlayer(openId).getRoom_name()), new Response(codeType.getServerMsg_goToSleep(), "有玩家入睡", clientPlayer));
        } else if (req_code.equals(codeType.getWake_up())) {
            // TODO:玩家醒来

            ClientPlayer clientPlayer = roomService.getClientPlayer(openId);
            Integer bedId = clientPlayer.getBedId();

            // 更新床位信息
            roomService.setBedEmpty(bedId);
            // 发送给房间内所有用户
            roomService.sendMsgOnRoom(roomService.getRoom(playerService.getPlayer(openId).getRoom_name()), new Response(codeType.getWake_up(), "有玩家醒来，玩家仍在房间", roomService.getClientPlayer(openId)));
            // 更新客户端的玩家信息
            clientPlayer.setBedId(null);
            roomService.updateClientPlayer(openId, clientPlayer);
        } else if (req_code.equals(codeType.getGet_server_members_count())) {
            // TODO:获取服务器内当前人数
            // 广播给连接上服务器的所有人员
            serverChannelGroup.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(new Response(codeType.getGet_server_members_count(), "获取服务器内当前人数", playerService.getServerMembers()))));

        }

    }

}
