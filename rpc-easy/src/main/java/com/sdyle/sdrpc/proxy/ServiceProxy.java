package com.sdyle.sdrpc.proxy;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import com.sdyle.sdrpc.RpcApplication;
import com.sdyle.sdrpc.config.RpcConfig;
import com.sdyle.sdrpc.constant.RpcConstant;
import com.sdyle.sdrpc.fault.retry.RetryStrategy;
import com.sdyle.sdrpc.fault.retry.RetryStrategyFactory;
import com.sdyle.sdrpc.fault.tolerant.TolerantStrategy;
import com.sdyle.sdrpc.fault.tolerant.TolerantStrategyFactory;
import com.sdyle.sdrpc.loadbalancer.LoadBalancer;
import com.sdyle.sdrpc.loadbalancer.LoadBalancerFactory;
import com.sdyle.sdrpc.model.RpcRequest;
import com.sdyle.sdrpc.model.RpcResponse;
import com.sdyle.sdrpc.model.ServiceMetaInfo;
import com.sdyle.sdrpc.protocol.*;
import com.sdyle.sdrpc.registry.Registry;
import com.sdyle.sdrpc.registry.RegistryFactory;
import com.sdyle.sdrpc.serializer.Serializer;
import com.sdyle.sdrpc.serializer.SerializerFactory;
import com.sdyle.sdrpc.server.tcp.VertxTcpClient;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.net.NetClient;

import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 服务代理（JDK 动态代理）
 *
 */
public class ServiceProxy implements InvocationHandler {

    /**
     * 调用代理
     *
     * @return
     * @throws Throwable
     */
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 指定序列化器
        final Serializer serializer = SerializerFactory.getInstance(RpcApplication.getRpcConfig().getSerializer());

        // 构造请求
        String serviceName = method.getDeclaringClass().getName();
        RpcRequest rpcRequest = RpcRequest.builder()
                .serviceName(serviceName)
                .methodName(method.getName())
                .parameterTypes(method.getParameterTypes())
                .args(args)
                .build();
        try {

            // 从注册中心获取服务提供者请求地址
            RpcConfig rpcConfig = RpcApplication.getRpcConfig();
            Registry registry = RegistryFactory.getInstance(rpcConfig.getRegistryConfig().getRegistry());
            ServiceMetaInfo serviceMetaInfo = new ServiceMetaInfo();
            serviceMetaInfo.setServiceName(serviceName);
            serviceMetaInfo.setServiceVersion(RpcConstant.DEFAULT_SERVICE_VERSION);
            List<ServiceMetaInfo> serviceMetaInfoList = registry.serviceDiscovery(serviceMetaInfo.getServiceKey());
            if (CollUtil.isEmpty(serviceMetaInfoList)) {
                throw new RuntimeException("暂无服务地址");
            }
            //ServiceMetaInfo selectedServiceMetaInfo = serviceMetaInfoList.get(0);

            //负载均衡
            LoadBalancer loadBalancer = LoadBalancerFactory.getInstance(rpcConfig.getLoadBalancer());
            Map<String, Object> requestParams = new HashMap<>();
            requestParams.put("methodName", rpcRequest.getMethodName());
            ServiceMetaInfo selectedServiceMetaInfo = loadBalancer.select(requestParams, serviceMetaInfoList);

            // 发送 TCP 请求
            // RetryStrategy retryStrategy = RetryStrategyFactory.getInstance(rpcConfig.getRetrystrategy());
            // RpcResponse rpcResponse = retryStrategy.doRetry(()->VertxTcpClient.doRequest(rpcRequest,selectedServiceMetaInfo));
            RpcResponse rpcResponse;
            try {
                RetryStrategy retryStrategy = RetryStrategyFactory.getInstance(rpcConfig.getRetrystrategy());
                rpcResponse = retryStrategy.doRetry(()->VertxTcpClient.doRequest(rpcRequest,selectedServiceMetaInfo));
            } catch (Exception e){
                TolerantStrategy tolerantStrategy = TolerantStrategyFactory.getInstance(rpcConfig.getTolerantStrategy());

                //容错机制
                Map<String, Object> context = new HashMap<>();
                context.put("rpcRequest", rpcRequest);
                context.put("serviceMetaInfo", selectedServiceMetaInfo);
                context.put("exception", e);

                rpcResponse = tolerantStrategy.doTolerant(context, e);
            }

            return rpcResponse.getData();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}

