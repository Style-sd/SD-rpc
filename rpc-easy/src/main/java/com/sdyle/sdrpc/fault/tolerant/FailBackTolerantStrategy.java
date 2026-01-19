package com.sdyle.sdrpc.fault.tolerant;

import com.sdyle.sdrpc.model.RpcRequest;
import com.sdyle.sdrpc.model.RpcResponse;
import com.sdyle.sdrpc.proxy.ServiceProxy;
import com.sdyle.sdrpc.proxy.ServiceProxyFactory;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * 降级到其他服务 - 容错策略
 *
 */
@Slf4j
public class FailBackTolerantStrategy implements TolerantStrategy {

    @Override
    public RpcResponse doTolerant(Map<String, Object> context, Exception e) {
        RpcResponse resp = new RpcResponse();

        RpcRequest rpcRequest = (RpcRequest) context.get("rpcRequest");
        if (rpcRequest == null) {
            log.error("FailBackTolerantStrategy: rpcRequest missing", e);
            resp.setMessage("FailBack failed: rpcRequest missing");
            return resp;
        }

        try {
            Class<?> serviceClass = Class.forName(rpcRequest.getServiceName());
            Object mock = ServiceProxyFactory.getMockProxy(serviceClass);

            Method method = mock.getClass().getMethod(
                    rpcRequest.getMethodName(),
                    rpcRequest.getParameterTypes()
            );

            Object result = method.invoke(mock, rpcRequest.getArgs());

            resp.setData(result);
            resp.setDataType(method.getReturnType());
            resp.setMessage("Fail Back Tolerant Strategy");
            return resp;

        } catch (Exception ex) {
            log.error("FailBack fallback failed", ex);
            resp.setMessage("FailBack fallback failed: " + ex.getClass().getSimpleName());
            return resp;
        }
    }
}
