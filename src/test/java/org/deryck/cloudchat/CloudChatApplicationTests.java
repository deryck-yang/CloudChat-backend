package org.deryck.cloudchat;

import org.deryck.cloudchat.dao.BedsDao;
import org.deryck.cloudchat.entity.Bed;
import org.deryck.cloudchat.service.RoomService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Set;

@SpringBootTest
class CloudChatApplicationTests {

    @Autowired
    private BedsDao dao;
    @Autowired
    private RoomService roomService;

    @Test
    void contextLoads() {

        roomService.setBedNoEmpty(2,"9B861F736EF54117AD1695F1A507FFD9706");
    }

}
