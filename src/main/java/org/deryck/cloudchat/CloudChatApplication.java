package org.deryck.cloudchat;

import org.deryck.cloudchat.entity.Bed;
import org.deryck.cloudchat.service.RoomService;
import org.deryck.cloudchat.until.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.event.EventListener;

import java.util.List;

@SpringBootApplication
public class CloudChatApplication {

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private RoomService roomService;

    public static void main(String[] args) {

        ConfigurableApplicationContext context = SpringApplication.run(CloudChatApplication.class, args);
        Server server = context.getBean(Server.class);

        try {
            server.execute();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 监听初始化事件
    @EventListener(ApplicationStartedEvent.class)// 在项目启动时执行
    public void initRouteData() {

        // 删除redis中缓存的所有的数据
        redisUtil.deleteKeysStartingWithWerewolfKill();
    }

}
