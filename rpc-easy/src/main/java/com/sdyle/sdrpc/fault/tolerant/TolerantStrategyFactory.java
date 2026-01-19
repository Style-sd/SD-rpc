package com.sdyle.sdrpc.fault.tolerant;

import com.sdyle.sdrpc.spi.SpiLoader;

/**
 * 容错策略工厂（工厂模式，用于获取容错策略对象）
 *
 */
public class TolerantStrategyFactory {

    /**
     * 默认容错策略
     */
    private static final TolerantStrategy DEFAULT_RETRY_STRATEGY = new FailFastTolerantStrategy();

    /**
     * 获取实例
     *
     * @param key
     * @return
     */
    public static TolerantStrategy getInstance(String key) {
        if (key == null || key.isBlank()){
            return DEFAULT_RETRY_STRATEGY;
        }
        try{
            return SpiLoader.getInstance(TolerantStrategy.class, key);
        } catch (RuntimeException e){
            return DEFAULT_RETRY_STRATEGY;
        }

    }

}
