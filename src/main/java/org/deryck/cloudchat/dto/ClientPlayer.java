package org.deryck.cloudchat.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 客户端玩家类，用于发给客户端的信息
 * */
@Data
@AllArgsConstructor
public class ClientPlayer {

    private String openId;

    private String nickname;

    private String gender;

    private Integer posX;

    private Integer posY;

    private Integer bedId;// 玩家所在床, null表示不在床上
}
