package com.cong.rpc.core.proxy.jdk;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.cong.rpc.core.model.RpcRequest;
import com.cong.rpc.core.model.RpcResponse;
import com.cong.rpc.core.serializer.Serializer;
import com.cong.rpc.core.serializer.kryo.KryoSerializeFactory;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
@Slf4j
public class MockServiceProxy implements InvocationHandler {
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        Class<?> methodReturnType = method.getReturnType();
        log.info("mock invoke {}", method.getName());
        return getDefaultObject(methodReturnType);
    }
    public Object getDefaultObject(Class<?> type) {
        if(type.isPrimitive()) {
            if (type==boolean.class) {
                return Boolean.FALSE;
            }else if (type==short.class) {
                return (short)0;
            }else if (type==int.class) {
                return 0;
            }else if (type==long.class) {
                return 0L;
            }
        }
        return null;
    }
}