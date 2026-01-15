package com.sdyle.example.provider;

import com.sdyle.example.common.model.User;
import com.sdyle.example.common.service.UserService;
import com.sdyle.sdrpc.RpcApplication;
import com.sdyle.sdrpc.registry.LocalRegistry;
import com.sdyle.sdrpc.server.HttpServer;
import com.sdyle.sdrpc.server.VertxHttpServer;

public class EasyProviderExample {

    public static void main(String[] args){
        RpcApplication.init();

        LocalRegistry.register(UserService.class.getName(), UserServiceImpl.class);

        HttpServer httpServer = new VertxHttpServer();
        httpServer.doStart(RpcApplication.getRpcConfig().getServerPort());
    }

}
