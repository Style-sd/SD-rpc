package com.sdyle.sdrpc.loadbalancer;

import com.sdyle.sdrpc.registry.EtcdRegistry;
import com.sdyle.sdrpc.registry.Registry;
import com.sdyle.sdrpc.spi.SpiLoader;

/**
 * 负载均衡器工厂（工厂模式，用于获取负载均衡器对象）
 *
 */
public class LoadBalancerFactory {

    /**
     * 默认负载均衡器
     */
    private static final LoadBalancer DEFAULT_LOAD_BALANCER = new RoundRobinLoadBalancer();


    /**
     * 获取实例
     *
     * @param key
     * @return
     */
    public static LoadBalancer getInstance(String key) {
        if(key == null || key.isBlank()){return DEFAULT_LOAD_BALANCER;}

        try{
            return SpiLoader.getInstance(LoadBalancer.class, key);
        } catch (RuntimeException e){
            return DEFAULT_LOAD_BALANCER;
        }

    }

}
