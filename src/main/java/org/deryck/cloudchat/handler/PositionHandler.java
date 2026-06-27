package org.deryck.cloudchat.handler;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.BinaryWebSocketFrame;
import org.deryck.cloudchat.dto.Room;
import org.deryck.cloudchat.service.PlayerService;
import org.deryck.cloudchat.service.RoomService;
import org.deryck.cloudchat.until.CodeType;
import org.msgpack.core.MessagePack;
import org.msgpack.core.MessageUnpacker;
import org.msgpack.value.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * @author ：Deryck
 * 解析二进制数据
 * 前端使用的msgpack5序列化，发送给服务器，服务器接收到数据后，再使用msgpack反序列化
 * */

public class PositionHandler extends SimpleChannelInboundHandler<BinaryWebSocketFrame> {

    // 日志
    private static final Logger logger = LoggerFactory.getLogger(PositionHandler.class);

    private PlayerService playerService;

    private RoomService roomService;

    private CodeType codeType;

    public PositionHandler(CodeType codeType,PlayerService playerService, RoomService roomService) {
        this.playerService = playerService;
        this.roomService = roomService;
        this.codeType = codeType;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, BinaryWebSocketFrame frame) throws Exception {
        // 获取二进制数据
        ByteBuf byteBuf = frame.content().retain();
        MessageUnpacker unpacker = null;
        // 创建一个字节数组 bytes，其长度等于 frame.content() 的可读字节数
        byte[] bytes = new byte[byteBuf.readableBytes()];
        try {
            // 将 frame.content() 中的可读字节读取到 bytes 数组中
            byteBuf.readBytes(bytes);
            // MessageUnpacker 对象用于解析 bytes 数组中的 MessagePack 格式的数据
            unpacker = MessagePack.newDefaultUnpacker(bytes);
            Map<Value, Value> map = unpacker.unpackValue().asMapValue().map();

            for (Map.Entry<Value, Value> entry : map.entrySet()) {
                // 获取房间
                Room room = roomService.getRoom(playerService.getPlayer(String.valueOf(entry.getValue().asStringValue())).getRoom_name());
                // 给房间内的所有成员发送位置信息
                // 序列化位置信息
                roomService.sendMsgOnRoomBytes(room,new BinaryWebSocketFrame(Unpooled.copiedBuffer(bytes)));
                break;
            }

        } finally {
            // 释放 ByteBuf 和 MessageUnpacker 对象
            byteBuf.release();
            if (unpacker != null) {
                unpacker.close();
            }
        }

    }



}
