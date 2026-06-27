package org.deryck.cloudchat.dto;

import io.netty.channel.ChannelHandlerContext;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 服务端玩家类
 * */
@Data
@AllArgsConstructor
public class ServerPlayer {

    // 唯一标识
    private String openId;

    // ctx
    private ChannelHandlerContext ctx;

    // 玩家昵称
    private String nickname;

    // 角色
    private String roles;

    // 玩家性别
    private String gender;

    // 玩家所在房间
    private String room_name;

}
