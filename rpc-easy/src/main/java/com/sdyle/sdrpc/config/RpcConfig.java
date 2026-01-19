package com.sdyle.sdrpc.config;

import com.sdyle.sdrpc.fault.retry.RetryStrategyKeys;
import com.sdyle.sdrpc.fault.tolerant.TolerantStrategyKeys;
import com.sdyle.sdrpc.loadbalancer.LoadBalancerKeys;
import com.sdyle.sdrpc.serializer.Serializer;
import com.sdyle.sdrpc.serializer.SerializerKeys;
import lombok.Data;

@Data
public class RpcConfig {

    private String name = "sd-rpc";

    private String version = "1.0";

    private String serverHost = "localhost";

    private Integer serverPort = 8080;

    private boolean mock = false;

    private String serializer = SerializerKeys.JDK;

    private RegistryConfig registryConfig = new RegistryConfig();

    private String loadBalancer = LoadBalancerKeys.ROUND_ROBIN;

    private String retrystrategy = RetryStrategyKeys.NO;

    private String tolerantStrategy = TolerantStrategyKeys.FAIL_FAST;


}
