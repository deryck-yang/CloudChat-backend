package org.deryck.cloudchat.dto;

import io.netty.channel.Channel;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.util.concurrent.GlobalEventExecutor;
import lombok.Getter;

/**
 * @author Deryck
 * 用于表示房间名和ChannelGroup的映射关系
 * 不记录房间人员信息
 * */

@Getter
public class Room extends DefaultChannelGroup {
    // 房间id
    private final Integer id;

    // 房间名
    private final String room_name;

    // 最大人数
    private final Integer max_player_num;

    // 构造函数
    public Room(String room_name,Integer max_player_num,Integer id) {
        super(room_name, GlobalEventExecutor.INSTANCE);// 使用GlobalEventExecutor.INSTANCE事件执行器,能够异步执行各个channel的事件
        this.room_name = room_name;
        this.max_player_num = max_player_num;
        this.id = id;
    }

    // 添加用户通道
    public boolean add(Channel channel) {

        return super.add(channel);
    }

    // 踢出用户通道
    public boolean remove(Channel channel) {

        return super.remove(channel);
    }

    // 踢出所有
    public void removeAll(){
        super.clear();
    }

}
