package com.sdyle.sdrpc.registry;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LocalRegistry {
    private static final Map<String, Class<?>> map = new ConcurrentHashMap<>();

    public static void register(String serverName, Class<?> serverImplclass){
        map.put(serverName,serverImplclass);
    }

    public static Class<?> get(String serverName){
        return map.get(serverName);
    }

    public static void remove(String serverName){
        map.remove(serverName);
    }


}
