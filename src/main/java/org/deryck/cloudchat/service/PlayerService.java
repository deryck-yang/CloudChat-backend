package org.deryck.cloudchat.service;

import org.deryck.cloudchat.dto.ServerPlayer;
import org.msgpack.core.MessageUnpacker;
import org.springframework.transaction.annotation.Transactional;

public interface PlayerService {

    // 创建用户会话信息
    void createPlayer(String openId, ServerPlayer serverPlayer);

    // 删除用户会话信息
    void deletePlayer(String openId);

    // 获取用户会话信息
    ServerPlayer getPlayer(String openId);

    // 设置用户会话信息
    void updatePlayer(String openId, ServerPlayer serverPlayer);

    // 根据sessionId获取openId
    String getOpenIdBySessionId(String sessionId);

    Integer getServerMembers();

}
