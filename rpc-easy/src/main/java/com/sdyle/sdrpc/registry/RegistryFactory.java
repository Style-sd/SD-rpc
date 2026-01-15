package com.sdyle.sdrpc.registry;

import com.sdyle.sdrpc.spi.SpiLoader;

/**
 * 注册中心工厂（用于获取注册中心对象）
 */
public class RegistryFactory {

    /**
     * 默认注册中心
     */
    private static final Registry DEFAULT_REGISTRY = new EtcdRegistry();

    /**
     * 获取实例
     *
     * @param key
     * @return
     */
    public static Registry getInstance(String key) {
        if(key == null || key.isBlank()){return DEFAULT_REGISTRY;}

        try{
            return SpiLoader.getInstance(Registry.class, key);
        } catch (RuntimeException e){
            return DEFAULT_REGISTRY;
        }

    }

}
