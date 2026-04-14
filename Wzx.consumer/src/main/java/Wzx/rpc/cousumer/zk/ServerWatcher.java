package Wzx.rpc.cousumer.zk;

import java.util.List;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.api.CuratorWatcher;
import org.apache.zookeeper.WatchedEvent;

public class ServerWatcher implements CuratorWatcher {

	public void process(WatchedEvent event) throws Exception {
		System.out.println("Agent节点发生变化------------------------");
		CuratorFramework client = ZooKeeperFactory.getClient();
		String path = event.getPath();
		client.getChildren().usingWatcher(this).forPath(path);
		List<String> newAgentPaths = client.getChildren().forPath(path);
		System.out.println("新的Agent列表: " + newAgentPaths);
		// 由于客户端直接连接到固定的Agent地址，这里可以根据需要重新连接到可用的Agent
	}
}
