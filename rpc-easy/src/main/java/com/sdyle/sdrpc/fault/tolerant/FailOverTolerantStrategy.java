package com.sdyle.sdrpc.fault.tolerant;

import com.sdyle.sdrpc.model.RpcRequest;
import com.sdyle.sdrpc.model.RpcResponse;
import com.sdyle.sdrpc.model.ServiceMetaInfo;
import com.sdyle.sdrpc.server.tcp.VertxTcpClient;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 转移到其他服务节点 - 容错策略
 *
 */
@Slf4j
public class FailOverTolerantStrategy implements TolerantStrategy {

    @Override
    public RpcResponse doTolerant(Map<String, Object> context, Exception e) {
        List<ServiceMetaInfo> serviceMetaInfo = (List<ServiceMetaInfo>) context.getOrDefault("serviceMetaInfo", new ArrayList<>());
        if(serviceMetaInfo == null){
            throw new RuntimeException("暂无其他服务可用");
        }

        RpcRequest request = (RpcRequest) context.getOrDefault("request", null);

        try{
            return VertxTcpClient.doRequest(request, serviceMetaInfo.get(0));
        } catch (Exception err){
            serviceMetaInfo.remove(0);
            context.put("serviceMetaInfo", serviceMetaInfo);
            return doTolerant(context, err);
        }

    }
}
