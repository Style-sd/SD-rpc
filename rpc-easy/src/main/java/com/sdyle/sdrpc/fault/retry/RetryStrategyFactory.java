package com.sdyle.sdrpc.fault.retry;

import com.sdyle.sdrpc.loadbalancer.LoadBalancer;
import com.sdyle.sdrpc.spi.SpiLoader;

/**
 * 重试策略工厂（用于获取重试器对象）
 *
 */
public class RetryStrategyFactory {

    /**
     * 默认重试器
     */
    private static final RetryStrategy DEFAULT_RETRY_STRATEGY = new NoRetryStrategy();


    /**
     * 获取实例
     *
     * @param key
     * @return
     */
    public static RetryStrategy getInstance(String key) {
        if(key == null || key.isBlank()){return DEFAULT_RETRY_STRATEGY;}

        try{
            return SpiLoader.getInstance(RetryStrategy.class, key);
        } catch (RuntimeException e){
            return DEFAULT_RETRY_STRATEGY;
        }

    }

}
