# web  server
- vertx -> httpserver
- 创建实例，
- 创建http服务器，
- 启动HTTP服务器，并监听端口，
- 监听并处理请求（接收，发送）

# 本地服务注册器 registry
- provider将自己的服务名和实现类注册进来
- 使用线程安全的CurrentHashMAP 存储信息，key：服务名，value：实现类（获取，删除，注册）

# 序列化/反序列化 serializer
- <T> T <-> byte[] (serialize)

# 提供请求处理器 model
- RpcRequest
- RpcResponse
- HttpServerHandler 序列化器，异步处理请求，构造返回体（获取要调用的服务实现类，通过反射调用
  ），响应（序列化

# 动态代理来发送请求
