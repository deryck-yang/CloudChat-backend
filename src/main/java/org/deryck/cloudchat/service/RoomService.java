package org.deryck.cloudchat.service;

import io.netty.handler.codec.http.websocketx.BinaryWebSocketFrame;
import org.apache.ibatis.annotations.Param;
import org.deryck.cloudchat.custom_exception.BusinessException;
import org.deryck.cloudchat.dto.ClientPlayer;
import org.deryck.cloudchat.dto.ServerPlayer;
import org.deryck.cloudchat.dto.Room;
import org.deryck.cloudchat.entity.Bed;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface RoomService {

    boolean createRoom(String room_name,Integer max_player_num, ServerPlayer serverPlayer) throws BusinessException;

    boolean removeRoom(String room_name);

    boolean addMember(String room_name, ServerPlayer serverPlayer, Integer score) throws BusinessException;

    boolean removeMember(String room_name, ServerPlayer serverPlayer);

    // 某房间是否存在
    boolean isExistRoom(String room_name);

    // 获取某房间的房主
    String getRoomOwner(String room_name);

    // 某用户是否已经加入某个房间
    boolean isMemberInRoom(String openId, String room_name);

    // 获取房间列表，房间名+人数
    Map<String,Set<String>> getRoomList();

    // 获取房间人数
    Integer getRoomMemberCount(String room_name);

    // 获取房间内所有成员的openId
    Set<String> getRoomMembersOpenId(String room_name);

    // 获取房间内所有成员的服务端信息
    Set<ServerPlayer> getRoomMembersInfo(String room_name);

    // 获取房间内所有成员的客户端信息
    Set<ClientPlayer> getRoomClientMembersInfo(String room_name);

    // 获取房间对象
    Room getRoom(String room_name);

    // 群组消息
    void sendMsgOnRoom(Room room, Object msg);

    // 二进制消息
    void sendMsgOnRoomBytes(Room room, BinaryWebSocketFrame msg);

    // 获取beds
    List<Bed> getRoomBeds(String type);

    // 更新有人入睡的床位信息
    void setBedNoEmpty(Integer bedId,String playerOpenId);

    // 更新有人醒来的床位信息
    void setBedEmpty(Integer bedId);

    // 更新客户端的clientPlayer
    void updateClientPlayer(String openId, ClientPlayer clientPlayer);

    // 获取客户端的玩家信息
    ClientPlayer getClientPlayer(String openId);

}
