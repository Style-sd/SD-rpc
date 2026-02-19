package com.sdyle.example.provider;

import cn.hutool.core.net.NetUtil;
import com.sdyle.example.common.service.UserService;
import com.sdyle.sdrpc.RpcApplication;
import com.sdyle.sdrpc.bootstrap.ProviderBootstrap;
import com.sdyle.sdrpc.config.RegistryConfig;
import com.sdyle.sdrpc.config.RpcConfig;
import com.sdyle.sdrpc.model.ServiceMetaInfo;
import com.sdyle.sdrpc.model.ServiceRegisterInfo;
import com.sdyle.sdrpc.registry.EtcdRegistry;
import com.sdyle.sdrpc.registry.LocalRegistry;
import com.sdyle.sdrpc.registry.Registry;
import com.sdyle.sdrpc.registry.RegistryFactory;
import com.sdyle.sdrpc.server.HttpServer;
import com.sdyle.sdrpc.server.VertxHttpServer;
import com.sdyle.sdrpc.server.tcp.VertxTcpServer;

import java.util.ArrayList;
import java.util.List;

/**
 * 服务提供者示例
 */
public class ProviderExample {

    public static void main(String[] args) {

        List<ServiceRegisterInfo> serviceRegisterInfoList = new ArrayList<>();
        ServiceRegisterInfo serviceRegisterInfo = new ServiceRegisterInfo<>(UserService.class.getName(), UserServiceImpl.class);
        serviceRegisterInfoList.add(serviceRegisterInfo);

        ProviderBootstrap.init(serviceRegisterInfoList);



//        // RPC 框架初始化
//        RpcApplication.init();
//
//        // 注册服务
//        String serviceName = UserService.class.getName();
//        LocalRegistry.register(serviceName, UserServiceImpl.class);
//
//        // 注册服务到注册中心
//        RpcConfig rpcConfig = RpcApplication.getRpcConfig();
//        Registry registry = RegistryFactory.getInstance(rpcConfig.getRegistryConfig().getRegistry());
//
//        ServiceMetaInfo serviceMetaInfo = new ServiceMetaInfo();
//        serviceMetaInfo.setServiceName(serviceName);
//        serviceMetaInfo.setServiceHost(rpcConfig.getServerHost());
//        serviceMetaInfo.setServicePort(rpcConfig.getServerPort());
//
//        try {
//            registry.register(serviceMetaInfo);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//
//        // 启动 web 服务
////        HttpServer httpServer = new VertxHttpServer();
////        httpServer.doStart(RpcApplication.getRpcConfig().getServerPort());
//
//        //TCP
//        VertxTcpServer vertxTcpServer = new VertxTcpServer();
//        vertxTcpServer.doStart(8080);
    }
}
