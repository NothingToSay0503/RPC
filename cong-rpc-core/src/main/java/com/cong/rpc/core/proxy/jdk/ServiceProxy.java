package com.cong.rpc.core.proxy.jdk;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.cong.rpc.core.RpcApplication;
import com.cong.rpc.core.config.RegistryConfig;
import com.cong.rpc.core.config.RpcConfig;
import com.cong.rpc.core.model.RpcRequest;
import com.cong.rpc.core.model.RpcResponse;
import com.cong.rpc.core.model.ServiceMetaInfo;
import com.cong.rpc.core.protocol.*;
import com.cong.rpc.core.registry.Registry;
import com.cong.rpc.core.registry.RegistryFactory;
import com.cong.rpc.core.serializer.Serializer;
import com.cong.rpc.core.serializer.SerializerFactory;
import com.cong.rpc.core.serializer.kryo.KryoSerializeFactory;
import com.cong.rpc.core.server.tcp.VertxTcpClient;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.net.NetClient;
import io.vertx.core.net.NetSocket;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 服务代理（JDK 动态代理）
 *
 * @author cong
 * @date 2024/03/07
 */
@Slf4j
public class ServiceProxy implements InvocationHandler {

    /**
     * 调用代理
     *
     * @param proxy  代理
     * @param method 方法
     * @param args   参数
     * @return {@link Object}
     * @throws Throwable 可投掷
     */
    //无注册中心，地址是写死的
//    @Override
//    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
//        // 指定序列化器
////        Serializer serializer = new KryoSerializeFactory();
//         final Serializer serializer= SerializerFactory.getInstance(RpcApplication.getRpcConfig().getSerializer());
//        // 构造请求
//        RpcRequest rpcRequest = RpcRequest.builder()
//                .serviceName(method.getDeclaringClass().getName())
//                .methodName(method.getName())
//                .parameterTypes(method.getParameterTypes())
//                .args(args)
//                .build();
//        try {
//            // 序列化
//            byte[] bodyBytes = serializer.serialize(rpcRequest);
//            // 发送请求
//            // todo 注意，这里地址被硬编码了（需要使用注册中心和服务发现机制解决）
//            try (HttpResponse httpResponse = HttpRequest.post("http://localhost:8080")
//                    .body(bodyBytes)
//                    .execute()) {
//                byte[] result = httpResponse.bodyBytes();
//                // 反序列化
//                RpcResponse rpcResponse = serializer.deserialize(result, RpcResponse.class);
//                return rpcResponse.getData();
//            }
//        } catch (IOException e) {
//            log.error("IOException", e);
//        }
//
//        return null;
//    }

//HTTP请求版本
//@Override
//public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
//    // 指定序列化器

    /// /        Serializer serializer = new KryoSerializeFactory();
//    final Serializer serializer= SerializerFactory.getSerializer(RpcApplication.getRpcConfig().getSerializer());
//    // 构造请求
//    RpcRequest rpcRequest = RpcRequest.builder()
//            .serviceName(method.getDeclaringClass().getName())
//            .methodName(method.getName())
//            .parameterTypes(method.getParameterTypes())
//            .args(args)
//            .build();
//    try {
//        // 序列化
//        byte[] bodyBytes = serializer.serialize(rpcRequest);
//        RpcConfig rpcConfig=RpcApplication.getRpcConfig();
//        Registry registry= RegistryFactory.getRegistry(rpcConfig.getRegistryConfig().getRegistry());
//        ServiceMetaInfo serviceMetaInfo=new ServiceMetaInfo();
//        serviceMetaInfo.setServiceName(method.getDeclaringClass().getName());
//        List<ServiceMetaInfo> serviceMetaInfos = registry.serviceDiscovery(serviceMetaInfo.getServiceKey());
//        if(CollUtil.isEmpty(serviceMetaInfos)){
//            throw new RuntimeException("暂无服务地址");
//        }
//        ServiceMetaInfo selectedServiceMetaInfo=serviceMetaInfos.get(0);
//        // 发送请求
//        // todo 注意，这里地址被硬编码了（需要使用注册中心和服务发现机制解决）
//        try (HttpResponse httpResponse = HttpRequest.post(selectedServiceMetaInfo.getServiceAddress())
//                .body(bodyBytes)
//                .execute()) {
//            byte[] result = httpResponse.bodyBytes();
//            // 反序列化
//            RpcResponse rpcResponse = serializer.deserialize(result, RpcResponse.class);
//            return rpcResponse.getData();
//        }
//    } catch (IOException e) {
//        log.error("IOException", e);
//    }
//
//    return null;
//}

//自定义协议请求版本
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 指定序列化器
//        Serializer serializer = new KryoSerializeFactory();
        final Serializer serializer = SerializerFactory.getSerializer(RpcApplication.getRpcConfig().getSerializer());
        // 构造请求
        RpcRequest rpcRequest = RpcRequest.builder()
                .serviceName(method.getDeclaringClass().getName())
                .methodName(method.getName())
                .parameterTypes(method.getParameterTypes())
                .args(args)
                .build();
        try {
            byte[] bytes = serializer.serialize(rpcRequest);
            RpcConfig rpcConfig = RpcApplication.getRpcConfig();
            Registry registry = RegistryFactory.getRegistry(rpcConfig.getRegistryConfig().getRegistry());
            ServiceMetaInfo serviceMetaInfo = new ServiceMetaInfo();
            serviceMetaInfo.setServiceName(method.getDeclaringClass().getName());
            List<ServiceMetaInfo> serviceMetaInfos = registry.serviceDiscovery(serviceMetaInfo.getServiceKey());
            if (CollUtil.isEmpty(serviceMetaInfos)) {
                throw new RuntimeException("暂无服务地址");
            }
            ServiceMetaInfo selectedServiceMetaInfo = serviceMetaInfos.get(0);
            RpcResponse rpcResponse = VertxTcpClient.doRequest(rpcRequest, selectedServiceMetaInfo);
            return rpcResponse.getData();
            }   catch (IOException e){
            System.out.println("调用失败");
            throw new RuntimeException("调用失败");
        }
    }
}