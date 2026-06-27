package org.deryck.cloudchat.handler;

import com.alibaba.fastjson.JSON;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.timeout.IdleStateEvent;
import org.deryck.cloudchat.pojo.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 处理心跳
 */

public class IdleStatusHandler extends ChannelDuplexHandler {

    // 日志
    private static final Logger logger = LoggerFactory.getLogger(IdleStatusHandler.class);
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent event = (IdleStateEvent) evt;

            switch (event.state()) {
                case READER_IDLE:// 读超时
                    logger.warn(ctx.channel().remoteAddress() +"读超时!");
                    ctx.channel().writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(new Response(-1,"长时间未操作！"))));
                    ctx.channel().close();
                    break;
                case WRITER_IDLE:// 写超时
                    break;
                case ALL_IDLE:// 读写超时
                    break;
            }
        }
    }

}
