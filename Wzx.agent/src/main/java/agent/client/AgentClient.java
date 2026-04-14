package agent.client;

import agent.constants.AgentConstants;
import agent.handler.AgentClientHandler;
import agent.zk.AgentZooKeeperFactory;
import com.alibaba.fastjson.JSONObject;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.DelimiterBasedFrameDecoder;
import io.netty.handler.codec.Delimiters;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import org.apache.curator.framework.CuratorFramework;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class AgentClient {
    private static final Bootstrap bootstrap = new Bootstrap();
    private static final EventLoopGroup group = new NioEventLoopGroup();
    private static final CopyOnWriteArrayList<ChannelFuture> channelFutures = new CopyOnWriteArrayList<>();
    private static final AtomicInteger position = new AtomicInteger(0);
    
    static {
        bootstrap.group(group)
                 .channel(NioSocketChannel.class)
                 .option(ChannelOption.SO_KEEPALIVE, true)
                 .handler(new ChannelInitializer<SocketChannel>() {
                     @Override
                     protected void initChannel(SocketChannel ch) throws Exception {
                         ch.pipeline().addLast(new DelimiterBasedFrameDecoder(Integer.MAX_VALUE, Delimiters.lineDelimiter()[0]));
                         ch.pipeline().addLast(new StringDecoder());
                         ch.pipeline().addLast(new StringEncoder());
                         ch.pipeline().addLast(new AgentClientHandler());
                     }
                 });
        
        refreshServerConnections();
    }
    
    private static void refreshServerConnections() {
        try {
            CuratorFramework client = AgentZooKeeperFactory.getClient();
            List<String> serverPaths = client.getChildren().forPath(AgentConstants.SERVER_PATH);
            
            channelFutures.clear();
            
            for (String path : serverPaths) {
                String[] parts = path.split("#");
                if (parts.length == 2) {
                    String host = parts[0];
                    int port = Integer.parseInt(parts[1]);
                    ChannelFuture future = bootstrap.connect(host, port).sync();
                    channelFutures.add(future);
                    System.out.println("Connected to backend server: " + host + ":" + port);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static String send(String request) {
        if (channelFutures.isEmpty()) {
            JSONObject errorResponse = new JSONObject();
            errorResponse.put("status", "error");
            errorResponse.put("message", "No backend servers available");
            return errorResponse.toJSONString();
        }
        
        int index = position.getAndIncrement() % channelFutures.size();
        if (index < 0) {
            index = 0;
            position.set(1);
        }
        
        ChannelFuture future = channelFutures.get(index);
        if (future.channel().isActive()) {
            future.channel().writeAndFlush(request + "\r\n");
            
            AgentClientHandler handler = (AgentClientHandler) future.channel().pipeline().get(AgentClientHandler.class);
            return handler.getResponse();
        } else {
            refreshServerConnections();
            return send(request);
        }
    }
}