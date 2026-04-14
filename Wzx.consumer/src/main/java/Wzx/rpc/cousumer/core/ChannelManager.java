package Wzx.rpc.cousumer.core;

import io.netty.channel.ChannelFuture;

public class ChannelManager {
	// 由于现在客户端直接连接到Agent，不再需要管理多个后端服务连接
	// 保留此类以保持兼容性
	
	public static void removeChnannel(ChannelFuture channel){
		// 不再需要
	}
	
	public static void addChnannel(ChannelFuture channel){
		// 不再需要
	}
	public static void clearChnannel(){
		// 不再需要
	}

	public static ChannelFuture get(Object i) {
		// 不再需要
		return null;
	}
	
}
