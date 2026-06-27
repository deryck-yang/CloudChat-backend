package org.deryck.cloudchat.service.Impl;

import org.deryck.cloudchat.dto.ServerPlayer;
import org.deryck.cloudchat.service.PlayerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 账号会话服务实现类
 * 使用hashMap
 */

@Service
public class PlayerServiceImpl implements PlayerService {

    // 日志
    private final Logger logger = LoggerFactory.getLogger(PlayerServiceImpl.class);

    // 服务端用户信息
    private final Map<String, ServerPlayer> playerMap = new ConcurrentHashMap<>();//<openId,Player>

    // ctx.channel().remoteAddress()与openId的映射，用于用户退出时进行一些操作如房主关闭房间
    private final Map<String,String> sessionIdMap = new ConcurrentHashMap<>();


    @Override
    public void createPlayer(String openId, ServerPlayer serverPlayer) {

        playerMap.put(openId, serverPlayer);
        sessionIdMap.put(serverPlayer.getCtx().channel().remoteAddress().toString(),openId);
        logger.info("createPlayer:"+this.getPlayer(openId));
    }

    @Override
    public void deletePlayer(String openId){

        playerMap.remove(openId);
        if (this.getPlayer(openId)==null){
            logger.info(openId+"成员已经删除!");
        }

    }

    @Override
    public ServerPlayer getPlayer(String openId) {
        return playerMap.get(openId);

    }

    @Override
    public void updatePlayer(String openId, ServerPlayer serverPlayer) {

        // 更新playerMap中key为openId的value
        playerMap.replace(openId, serverPlayer);

        logger.info("updatePlayer:"+this.getPlayer(openId));
    }

    @Override
    public String getOpenIdBySessionId(String sessionId) {
        return sessionIdMap.get(sessionId);
    }


    // 返回当前服务器人数
    public Integer getServerMembers(){
        return playerMap.size();
    }


}
