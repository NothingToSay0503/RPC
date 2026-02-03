package com.cong.rpc.core.server;

import com.cong.rpc.core.RpcApplication;
import com.cong.rpc.core.model.RpcRequest;
import com.cong.rpc.core.model.RpcResponse;
import com.cong.rpc.core.registry.LocalRegistry;
import com.cong.rpc.core.serializer.Serializer;
import com.cong.rpc.core.serializer.SerializerFactory;
import com.cong.rpc.core.serializer.jdk.JdkSerializer;
import com.cong.rpc.core.serializer.kryo.KryoSerializeFactory;
import io.vertx.core.Handler;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.http.HttpServerRequest;
import io.vertx.core.http.HttpServerResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.lang.reflect.Method;

/**
 * HTTP 请求处理
 *
 * @author cong
 * @date 2024/03/07
 */
@Slf4j
public class HttpServerHandler implements Handler<HttpServerRequest> {

    @Override
    public void handle(HttpServerRequest request) {
        System.out.println("处理消费者请求");
        // 指定序列化器
//        final Serializer serializer = new KryoSerializeFactory();
//        final Serializer serializer = new JdkSerializer();
        final Serializer serializer= SerializerFactory.getSerializer(RpcApplication.getRpcConfig().getSerializer());
        System.out.println("采用序列化器"+serializer.getClass().getName());
        // 记录日志
        log.info("Received request: " + request.method() + " " + request.uri());
        System.out.println("Received request: " + request.method() + " " + request.uri());

        // 异步处理 HTTP 请求
        request.bodyHandler(body -> {
            byte[] bytes = body.getBytes();
            RpcRequest rpcRequest = null;
            try {
                rpcRequest = serializer.deserialize(bytes, RpcRequest.class);
                System.out.println("Received request：请求对象"+rpcRequest.toString());
            } catch (Exception e) {
                log.error("Deserialize error", e);
            }

            // 构造响应结果对象
            RpcResponse rpcResponse = new RpcResponse();
            // 如果请求为 null，直接返回
            if (rpcRequest == null) {
                rpcResponse.setMessage("rpcRequest is null");
                doResponse(request, rpcResponse, serializer);
                return;
            }

            try {
                // 获取要调用的服务实现类，通过反射调用
                Class<?> implClass = LocalRegistry.get(rpcRequest.getServiceName());
                Method method = implClass.getMethod(rpcRequest.getMethodName(), rpcRequest.getParameterTypes());
                Object result = method.invoke(implClass.newInstance(), rpcRequest.getArgs());
                // 封装返回结果
                rpcResponse.setData(result);
                rpcResponse.setDataType(method.getReturnType());
                rpcResponse.setMessage("ok");
                System.out.println("调用服务实现类："+implClass.getName());
                System.out.println("调用服务实现类方法："+method.getName());
                System.out.println("Received response：响应对象"+rpcResponse.toString());
            } catch (Exception e) {
                log.error("Invoke error", e);
                rpcResponse.setMessage(e.getMessage());
                rpcResponse.setException(e);
            }
            // 响应
            doResponse(request, rpcResponse, serializer);
        });
    }

    /**
     * 做响应
     * 响应
     *
     * @param request     请求
     * @param rpcResponse RPC 响应
     * @param serializer  序列化程序
     */
    void doResponse(HttpServerRequest request, RpcResponse rpcResponse, Serializer serializer) {
        HttpServerResponse httpServerResponse = request.response()
                .putHeader("content-type", "application/json");
        try {
            // 序列化
            byte[] serialized = serializer.serialize(rpcResponse);
            httpServerResponse.end(Buffer.buffer(serialized));
        } catch (IOException e) {
            log.error("Serialize error", e);
            httpServerResponse.end(Buffer.buffer());
        }
    }
}
