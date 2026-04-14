# Wzx.rpc

## Introduction
**本人学习Netty后决定自己写1个基于Netty、Zookeeper、Spring的轻量级RPC框架，收获颇丰，不过本人才疏学浅，难免有所疏漏，若有批评和建议请发到邮箱13667463223@163.com**

## 项目架构

Wzx.rpc是一个基于Netty、Zookeeper和Spring的轻量级RPC框架，包含以下核心组件：

```
┌─────────────┐      ┌─────────────┐      ┌─────────────┐
│  客户端     │──────│   Agent层   │──────│  服务端     │
└─────────────┘      │  (流量控制)  │      └─────────────┘
                    └─────────────┘
```

### 核心模块
- **Wzx.consumer**：客户端模块，负责服务调用
- **Wzx.agent**：Agent层，负责流量控制和负载均衡
- **Wzx.rpc**：服务端模块，负责服务提供

## Features
- **支持长连接**：基于Netty实现的长连接通信
- **支持异步调用**：通过ResultFuture实现异步处理
- **支持心跳检测**：确保连接可靠性
- **支持JSON序列化**：简化数据传输
- **接近零配置**：基于注解实现服务调用
- **基于Zookeeper实现服务注册中心**：实现服务的自动发现与注册
- **支持客户端连接动态管理**：优化连接资源
- **支持客户端服务监听、发现功能**：实时感知服务状态
- **支持服务端服务注册功能**：自动注册服务到Zookeeper
- **基于Netty4.X版本实现**：利用Netty的高性能网络通信能力
- **Agent层流量控制**：基于令牌桶算法实现流量控制
- **Agent层负载均衡**：实现轮询负载均衡策略

## 技术栈
- **网络通信**：Netty 4.X
- **服务注册与发现**：Zookeeper + Curator
- **依赖注入**：Spring
- **序列化**：JSON (Fastjson)
- **项目管理**：Maven

## 工作流程

1. **服务注册**：服务端启动时，将带有@Remote注解的服务实现类注册到Zookeeper
2. **服务发现**：Agent启动时，从Zookeeper获取服务列表并建立连接
3. **客户端连接**：客户端启动时，连接到Agent
4. **远程调用**：客户端通过@RemoteInvoke注解标记的接口，使用动态代理实现远程调用
5. **流量控制**：Agent接收请求，进行流量控制，检查是否超过限制
6. **负载均衡**：Agent轮询选择后端服务并转发请求
7. **请求处理**：服务端接收请求，根据请求信息调用对应的服务实现
8. **响应返回**：服务端将处理结果序列化后返回给Agent
9. **结果处理**：Agent接收响应并返回给客户端

## Quick Start

### 服务端开发
1. **在服务端的Service下添加你自己的Service,并加上@Service注解**
   ```java
   @Service
   public class TestService {
       public void test(User user){
           System.out.println("调用了TestService.test");
       }
   }
   ```

2. **生成1个服务接口并生成1个实现该接口的类**
   ###### 接口如下
   ```java
   public interface TestRemote {
       public Response testUser(User user);  
   }
   ```
   ###### 实现类如下，为你的实现类添加@Remote注解，该类是你真正调用服务的地方，你可以生成自己想返回给客户端的任何形式的Response

   ```java 
   @Remote
   public class TestRemoteImpl implements TestRemote{
       @Resource
       private TestService service;
       public Response testUser(User user){
           service.test(user);
           Response response = ResponseUtil.createSuccessResponse(user);
           return response;
       }
   }
   ```

### Agent层配置
1. **修改流量控制参数**（可选）
   打开 `Wzx.agent/src/main/java/agent/handler/AgentServerHandler.java`
   ```java
   // 默认每秒1000个请求
   private static final FlowController flowController = new FlowController(1000);
   ```

2. **启动Agent服务**
   ```bash
   java -jar Wzx.agent/target/Wzx.agent-1.0-SNAPSHOT.jar
   ```

### 客户端开发
1. **在客户端生成一个接口，该接口为你要调用的接口**
   ```java
   public interface TestRemote {
       public Response testUser(User user);
   }
   ```

2. **使用**
   在你要调用的地方生成接口形式的属性，为该属性添加@RemoteInvoke注解
   ```java
   @RunWith(SpringJUnit4ClassRunner.class)
   @ContextConfiguration(classes=RemoteInvokeTest.class)
   @ComponentScan("\\")
   public class RemoteInvokeTest {
       @RemoteInvoke
       public static TestRemote userremote;
       public static User user;
       @Test
       public void testSaveUser(){
           User user = new User();
           user.setId(1000);
           user.setName("张三");
           userremote.testUser(user);
       }
   }
   ```

## 部署指南

### 前提条件
- JDK 1.8+
- Maven 3.0+
- Zookeeper 3.4+

### 编译项目
```bash
# 编译服务端
cd Wzx.rpc
mvn clean install -DskipTests

# 编译Agent
cd ../Wzx.agent
mvn clean install -DskipTests

# 编译客户端
cd ../Wzx.consumer
mvn clean install -DskipTests
```

### 启动顺序
1. **启动Zookeeper**
   ```bash
   zkServer.sh start
   ```

2. **启动服务端**（可启动多个实例）
   ```bash
   # 实例1
   java -jar Wzx.rpc/target/rpc-0.0.1-SNAPSHOT.jar
   
   # 实例2（不同端口）
   java -Dserver.port=8081 -jar Wzx.rpc/target/rpc-0.0.1-SNAPSHOT.jar
   ```

3. **启动Agent**
   ```bash
   java -jar Wzx.agent/target/Wzx.agent-1.0-SNAPSHOT.jar
   ```

4. **启动客户端**
   ```bash
   java -jar Wzx.consumer/target/Wzx.consumer-0.0.1-SNAPSHOT.jar
   ```

## 性能测试

### 测试结果
- **一万次调用结果**

![1w次调用结果](https://gitee.com/wzxiao-upup/RPCdemo/raw/master/%E5%9B%BE1.png)

- **十万次调用结果**

![10w次调用结果](https://gitee.com/wzxiao-upup/RPCdemo/raw/master/%E5%9B%BE2.png)

# Overview

![输入图片说明](https://gitee.com/wzxiao-upup/RPCdemo/raw/master/%E6%9E%B6%E6%9E%84%E6%8F%8F%E8%BF%B0%E5%9B%BE.png)

## 项目结构

```
Wzx.rpc/
├── src/main/java/
│   ├── Remote/           # 服务接口和实现
│   ├── annotation/       # 注解定义
│   ├── bean/             # Netty初始化
│   ├── client/           # 客户端
│   ├── constants/        # 常量定义
│   ├── controller/       # 控制器
│   ├── factory/          # ZooKeeper工厂
│   ├── future/           # 异步结果
│   ├── handler/          # 服务端处理器
│   ├── medium/           # 服务管理
│   ├── model/            # 数据模型
│   ├── server/           # 服务端启动
│   ├── service/          # 业务服务
│   └── util/             # 工具类

Wzx.agent/
├── src/main/java/agent/
│   ├── client/           # 与后端服务通信
│   ├── constants/        # 常量定义
│   ├── flow/             # 流量控制
│   ├── handler/          # 请求处理
│   ├── server/           # Agent服务器
│   └── zk/               # Zookeeper操作

Wzx.consumer/
├── src/main/java/Wzx/rpc/
│   ├── cousumer/         # 客户端核心
│   │   ├── annotation/   # 注解定义
│   │   ├── constans/     # 常量定义
│   │   ├── core/         # 核心组件
│   │   ├── handler/      # 客户端处理器
│   │   ├── param/        # 请求响应参数
│   │   ├── proxy/        # 动态代理
│   │   └── zk/           # Zookeeper操作
│   └── user/             # 用户服务
```

## 核心特性详解

### 1. 服务注册与发现
- **服务注册**：服务端启动时自动注册到Zookeeper
- **服务发现**：Agent自动发现和管理服务端
- **动态更新**：服务端上下线时自动更新连接

### 2. 流量控制
- **令牌桶算法**：精确控制流量速率
- **突发流量处理**：允许合理的突发流量
- **服务保护**：防止后端服务过载

### 3. 负载均衡
- **轮询算法**：均匀分发请求到多个服务端
- **动态调整**：根据服务端数量自动调整策略
- **故障转移**：当服务端不可用时自动切换

### 4. 远程调用
- **基于注解**：使用@RemoteInvoke注解实现远程调用
- **动态代理**：通过CGLIB实现动态代理
- **异步处理**：支持异步调用和回调

## 总结

Wzx.rpc是一个轻量级的RPC框架，通过Agent层实现了流量控制和负载均衡，提高了系统的可靠性和可扩展性。框架基于Netty实现高性能网络通信，基于Zookeeper实现服务注册与发现，基于Spring实现依赖注入，整体架构清晰，易于理解和扩展。

该框架适合学习RPC原理和构建简单的分布式系统，也可以作为实际项目的基础框架进行扩展和定制。