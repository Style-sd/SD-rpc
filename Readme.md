# sd-rpc

sd-rpc 是一个轻量级、可扩展的 Java RPC 框架，实现了从 **消费者无感调用** 到 **服务注册发现 / 负载均衡 / 自定义协议 / 半包粘包处理 / 多序列化 / 重试与容错 / Spring Boot Starter** 的完整链路。

---

## 📌 架构总览

![img_3.png](img_3.png)
- **Consumer**：动态代理生成 `ServiceProxy` → 组装 `RpcRequest` → 选择 `RequestSender(HTTP/TCP)` → 编码发送
- **Provider**：TCP/Web Server 接收 → 处理半包粘包（RecordParser）→ 解码得到 `RpcRequest` → 路由到本地服务 → 返回 `RpcResponse`
- **Registry**：Etcd 注册中心 + TTL 续期 + Watch 监听；Consumer 侧本地缓存服务节点并自动更新
- **SPI 扩展点**：Serializer / LoadBalancer / Retry / FaultTolerance / Registry 等组件均可插拔扩展

---

## ✨ 功能特性
### 1）核心链路模块
- 消费者调用（动态代理）
- 序列化器（Jdk、Hessian、Kryo和Json）
- 网络服务端与请求处理器（VertxTcpServer / Handler）
- 注册中心（Etcd）
- 负载均衡（轮询、随机和一致性Hash）
- 重试策略（不重试，固定间隔重试）
- 容错策略（Fail-Fast 快速失败、Fail-Safe 静默处理）
- SPI 扩展机制（SpiLoader）

### 2）消费者无感调用（Proxy）
- 基于 **JDK 动态代理 + 工厂模式** 实现：
    - `ServiceProxyFactory` 生成代理对象 `ServiceProxy`
    - 对接口方法调用无侵入，像调用本地方法一样调用远程服务
- 支持 **Mock 代理**：`MockServiceProxy` 在无 Provider 场景下返回模拟数据，便于联调/测试

### 3）全局配置加载
- 通过 **双检锁单例** 维护全局 `RpcConfig`
- 使用 **Hutool Props** 支持 `.properties / .yml / .yaml` 多环境配置加载

### 4）多序列化实现
- 定义 `Serializer` 接口，内置：
    - JSON
    - Kryo（ThreadLocal 解决线程安全）
    - Hessian
    - （可扩展：Protobuf 等）
- `SerializerFactory + SerializerKeys` 统一创建与管理

### 5）自定义协议 & 高性能传输
- 由于 HTTP 头信息较多，引入 **自定义 RPC 协议**
- 基于 **Vert.x TCP Server** + **紧凑消息结构**
- 统一消息包装：`ProtocolMessage<RpcRequest>` / `ProtocolMessage<RpcResponse>`
- 编解码：`Encoder / Decoder` 对 header 与 body 进行编码解码

### 6）半包/粘包处理
- 使用 **Vert.x RecordParser** 解决 TCP 半包/粘包问题
- 使用装饰器模式封装 `TcpBufferHandlerWrapper`，对原有处理器进行增强，提高可维护性

### 7）注册中心（Etcd）& 发现优化
- 基于 **Etcd（Jetcd KVClient）** 存储服务与节点信息，层级结构组织
- TTL + 定时续期实现心跳，节点下线后自动清理注册信息
- Consumer 侧：
    - `ConsumerServiceCache` 本地缓存服务节点，减少频繁访问注册中心
    - 使用 Etcd **Watch** 监听节点变化/过期，自动刷新缓存

### 8）负载均衡、重试与容错（服务治理）
- 负载均衡：
    - Random / RoundRobin / ConsistentHash 等算法
- 重试机制：
    - 基于 Guava Retrying，实现 fixedWait 等策略
- 容错机制：
    - FailSafe / FailFast

### 9）注解驱动 Starter
- 封装 Provider/Consumer 启动类，提供 Spring Boot Starter：
    - 一条注解即可注册服务 Bean
    - 一条注解即可注入服务调用代理对象

---



