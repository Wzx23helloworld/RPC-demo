package agent.handler;

import agent.flow.FlowController;
import agent.client.AgentClient;
import com.alibaba.fastjson.JSONObject;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

public class AgentServerHandler extends ChannelInboundHandlerAdapter {
    private static final FlowController flowController = new FlowController(1000);
    
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (!flowController.tryAcquire()) {
            JSONObject errorResponse = new JSONObject();
            errorResponse.put("status", "error");
            errorResponse.put("message", "Rate limit exceeded");
            ctx.channel().writeAndFlush(errorResponse.toJSONString() + "\r\n");
            return;
        }
        
        String response = AgentClient.send(msg.toString());
        ctx.channel().writeAndFlush(response + "\r\n");
    }
    
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        cause.printStackTrace();
        ctx.close();
    }
}