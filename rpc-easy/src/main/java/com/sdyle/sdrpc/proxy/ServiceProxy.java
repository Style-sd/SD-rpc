package com.sdyle.sdrpc.proxy;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.sdyle.sdrpc.RpcApplication;
import com.sdyle.sdrpc.config.RegistryConfig;
import com.sdyle.sdrpc.config.RpcConfig;
import com.sdyle.sdrpc.constant.RpcConstant;
import com.sdyle.sdrpc.model.RpcRequest;
import com.sdyle.sdrpc.model.RpcResponse;
import com.sdyle.sdrpc.model.ServiceMetaInfo;
import com.sdyle.sdrpc.registry.Registry;
import com.sdyle.sdrpc.registry.RegistryFactory;
import com.sdyle.sdrpc.serializer.JdkSerializer;
import com.sdyle.sdrpc.serializer.Serializer;
import com.sdyle.sdrpc.serializer.SerializerFactory;

import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.List;


public class ServiceProxy implements InvocationHandler {

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {

        // 指定序列化器
        final Serializer serializer = SerializerFactory.getInstance(RpcApplication.getRpcConfig().getSerializer());

        RpcRequest rpcRequest = RpcRequest.builder()
                .serviceName(method.getDeclaringClass().getName())
                .methodName(method.getName())
                .parameterTypes(method.getParameterTypes())
                .args(args)
                .build();

        try {
            byte[] bytes = serializer.serialize(rpcRequest);

            // 从注册中心获取请求地址
            RpcConfig rpcConfig = RpcApplication.getRpcConfig();
            Registry registry = RegistryFactory.getInstance(rpcConfig.getRegistryConfig().getRegistry());

            //查询注册中心中需要的service的key：name+version
            ServiceMetaInfo serviceMetaInfo = new ServiceMetaInfo();
            serviceMetaInfo.setServiceName(rpcRequest.getServiceName());
            serviceMetaInfo.setServiceVersion(RpcConstant.DEFAULT_SERVICE_VERSION);
            List<ServiceMetaInfo> serviceMetaInfoList = registry.serviceDiscovery(serviceMetaInfo.getServiceKey());

            if(CollUtil.isEmpty(serviceMetaInfoList)){
                throw new RuntimeException("not service");
            }
            ServiceMetaInfo serviceMetaInfoselected = serviceMetaInfoList.get(0);

            //代理发送请求
            try(HttpResponse httpResponse = HttpRequest.post(serviceMetaInfoselected.getServiceAddress())
                    .body(bytes)
                    .execute()){
                byte[] result = httpResponse.bodyBytes();

                RpcResponse rpcResponse = serializer.deserialize(result, RpcResponse.class);
                return rpcResponse.getData();
            }
        }
        catch (IOException e){
            e.printStackTrace();
        }

        return null;
    }
}
