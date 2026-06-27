package org.deryck.cloudchat;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.stream.ChunkedWriteHandler;
import io.netty.handler.timeout.IdleStateHandler;
import io.netty.util.concurrent.GlobalEventExecutor;
import org.deryck.cloudchat.handler.IdleStatusHandler;
import org.deryck.cloudchat.handler.PositionHandler;
import org.deryck.cloudchat.handler.ServerHandler;
import org.deryck.cloudchat.service.PlayerService;
import org.deryck.cloudchat.service.RoomService;
import org.deryck.cloudchat.until.CodeType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author deryck
 * @date 2024/10/12
 * cloudchat服务端
 */
@Component
public class Server {

    // 将application.yml中的server.port属性注入到port中
    @Value("${server.port}")
    private Integer port;

    // autowired自动注入，由spring统一管理，保证唯一性
    @Autowired
    private CodeType codeType;
    @Autowired
    private PlayerService playerService;
    @Autowired
    private RoomService roomService;
    // 记录服务器的所有连接
    public static final DefaultChannelGroup serverChannelGroup = new DefaultChannelGroup(GlobalEventExecutor.INSTANCE);

    public void execute() {
        EventLoopGroup bossGroup = new NioEventLoopGroup();
        EventLoopGroup workerGroup = new NioEventLoopGroup();
        try {

            ServerBootstrap serverBootstrap = new ServerBootstrap();
            serverBootstrap.group(bossGroup,workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>(){
                        @Override
                        protected void initChannel(SocketChannel socketChannel) throws Exception {
                            socketChannel.pipeline().addLast(new IdleStateHandler(5,5,5));
                            socketChannel.pipeline().addLast(new HttpServerCodec());// http编解码
                            socketChannel.pipeline().addLast(new ChunkedWriteHandler());// 块写
                            socketChannel.pipeline().addLast(new HttpObjectAggregator(1024*64));// 聚合器
                            socketChannel.pipeline().addLast(new WebSocketServerProtocolHandler("/cc"));
                            socketChannel.pipeline().addLast(new ServerHandler(codeType, playerService,roomService));
                            socketChannel.pipeline().addLast(new PositionHandler(codeType,playerService,roomService));
                            socketChannel.pipeline().addLast(new IdleStatusHandler());
                        }
                    });
            ChannelFuture f = serverBootstrap.bind(port).sync();// 绑定端口，返回future
            f.channel().closeFuture().sync();// 监听关闭事件，若有关闭指令便阻塞式关闭服务器
            // sync：阻塞式等待，执行到该指令时候线程会阻塞，直到执行完毕才执行下一行代码
        } catch (InterruptedException e) {

            throw new RuntimeException(e);
        } finally {
            bossGroup.shutdownGracefully();
            workerGroup.shutdownGracefully();

        }
    }
}