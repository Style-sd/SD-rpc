package com.sdyle.sdrpc;

import com.sdyle.sdrpc.config.RegistryConfig;
import com.sdyle.sdrpc.config.RpcConfig;
import com.sdyle.sdrpc.constant.RpcConstant;
import com.sdyle.sdrpc.registry.Registry;
import com.sdyle.sdrpc.registry.RegistryFactory;
import com.sdyle.sdrpc.utils.ConfigUtils;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RpcApplication {

    private static volatile RpcConfig rpcConfig;

    /*
    初始化
     */
    public static void init(){
        RpcConfig newrpcConfig;
        try{
            newrpcConfig = ConfigUtils.loadConfig(RpcConfig.class, RpcConstant.DEFAULT_CONFIG_PREFIX);
        }
        catch (Exception e){
            newrpcConfig = new RpcConfig();
        }
        init(newrpcConfig);
    }

    public static void init(RpcConfig newRpcConfig) {

        // 只允许初始化一次
        if (rpcConfig != null) {
            log.warn("rpc already initialized, ignore re-init. currentConfig = {}", rpcConfig);
            return;
        }
        synchronized (RpcApplication.class) {
            if (rpcConfig != null) {
                log.warn("rpc already initialized, ignore re-init. currentConfig = {}", rpcConfig);
                return;
            }
            rpcConfig = newRpcConfig;
            // 注册中心初始化
            RegistryConfig registryConfig = rpcConfig.getRegistryConfig();
            Registry registry = RegistryFactory.getInstance(registryConfig.getRegistry());
            registry.init(registryConfig);
            log.info("registry init, config = {}", registryConfig);
            log.info("rpc init, config = {}", rpcConfig);

            Runtime.getRuntime().addShutdownHook(new Thread(registry::destroy));
        }
    }

    public static RpcConfig getRpcConfig(){
        if(rpcConfig == null){
            synchronized (RpcApplication.class){
                if(rpcConfig == null){
                    init();
                }
            }
        }
        return rpcConfig;
    }


}
