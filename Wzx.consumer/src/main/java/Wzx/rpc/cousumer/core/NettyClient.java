
package Wzx.rpc.cousumer.core;

import java.util.List;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.api.CuratorWatcher;

import com.alibaba.fastjson.JSONObject;

import Wzx.rpc.cousumer.constans.Constans;
import Wzx.rpc.cousumer.handler.SimpleClientHandler;
import Wzx.rpc.cousumer.param.ClientRequest;
import Wzx.rpc.cousumer.param.Response;
import Wzx.rpc.cousumer.zk.ServerWatcher;
import Wzx.rpc.cousumer.zk.ZooKeeperFactory;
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

public class NettyClient {
//	public static Set<String> realServerPath = new HashSet<String>();//去重and去序列号
	public static final Bootstrap b = new Bootstrap();


	private static ChannelFuture f = null;
	
	static{
		String host = "localhost";
		int port = 9090; // Agent端口
		
		EventLoopGroup work = new NioEventLoopGroup();
		try {
		b.group(work)
			.channel(NioSocketChannel.class)
			.option(ChannelOption.SO_KEEPALIVE, true)
			.handler(new ChannelInitializer<SocketChannel>() {
					@Override
					protected void initChannel(SocketChannel ch) throws Exception {
						
						ch.pipeline().addLast(new DelimiterBasedFrameDecoder(Integer.MAX_VALUE, Delimiters.lineDelimiter()[0]));
						ch.pipeline().addLast(new StringDecoder());//字符串解码器
						ch.pipeline().addLast(new StringEncoder());//字符串编码器
						ch.pipeline().addLast(new SimpleClientHandler());//业务逻辑处理处
					}
			});
				
			// 连接到Agent
			f = b.connect(host, port).sync();
			System.out.println("Connected to Agent server: " + host + ":" + port);
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	public static Response send(ClientRequest request){
		if (f != null && f.channel().isActive()) {
			f.channel().writeAndFlush(JSONObject.toJSONString(request)+"\r\n");
			Long timeOut = 60l;
			ResultFuture future = new ResultFuture(request);
			return future.get(timeOut);
		} else {
			// 连接失效，返回错误
			Response response = new Response();
			response.setCode("99999");
			response.setMsg("Agent connection failed");
			return response;
		}

	}
	
}
