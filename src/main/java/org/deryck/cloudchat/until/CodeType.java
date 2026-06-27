package org.deryck.cloudchat.until;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author deryck
 * 定义不同的请求类型
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Component
@ConfigurationProperties("code.type")
public class CodeType {

    // 客户端消息

    private Integer heart_beat;

    private Integer init_session;

    private Integer create_room;

    private Integer delete_room;

    private Integer join_room;

    private Integer leave_room;

    private Integer get_room_list;

    private Integer get_room_members;

    private Integer send_chat_msg;

    private Integer get_beds;

    private Integer go_to_sleep;

    private Integer wake_up;

    private Integer get_server_members_count;// 获取服务器成员

    // 服务器消息
    private Integer error;
    // 有新玩家加入房间
    public Integer serverMsg_addMember;

    public Integer serverMsg_deleteRoom;
    // 玩家离开房间
    private Integer serverMsg_deleteMember;
    // 玩家聊天信息
    private Integer serverMsg_updateMemberMsg;
    // 有玩家入睡
    private Integer serverMsg_goToSleep;
    // 睡醒
    private Integer serverMsg_wakeUp;


}
