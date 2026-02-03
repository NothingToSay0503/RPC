package com.cong.rpc.core.server.tcp;


import com.cong.rpc.core.model.RpcRequest;
import com.cong.rpc.core.model.RpcResponse;
import com.cong.rpc.core.protocol.ProtocolMessage;
import com.cong.rpc.core.protocol.ProtocolMessageDecoder;
import com.cong.rpc.core.protocol.ProtocolMessageEncoder;
import com.cong.rpc.core.protocol.ProtocolMessageTypeEnum;
import com.cong.rpc.core.registry.LocalRegistry;
import io.vertx.core.Handler;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.net.NetSocket;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

//public class TcpServerHandler implements Handler<NetSocket> {
//    //逻辑: 拿buffer字节流解码为协议消息对象 protocolMessage
//    // 从protocolMessage得到请求的信息，查本地注册表得到要调用的服务类名
//    // 再根据方法名，参数类型列表 参数列表 调用服务类的实现类的方法
//    //根据方法执行结果，构造Response对象  编码返回响应
//    @Override
//    public void handle(NetSocket netSocket) {
//        netSocket.handler(buffer -> {
//            ProtocolMessage<RpcRequest> protocolMessage;
//            try {
//                protocolMessage= (ProtocolMessage<RpcRequest>) ProtocolMessageDecoder.decode(buffer);
//            } catch (IOException e) {
//                System.out.println("协议解码出错");
//                throw new RuntimeException("协议解码出错");
//            }
//            RpcRequest rpcRequest = protocolMessage.getBody();
//            //处理请求 构造相应结果对象
//            RpcResponse rpcResponse = new RpcResponse();
//            try {
//                Class<?> implClass = LocalRegistry.get(rpcRequest.getServiceName());
//                Method method = implClass.getMethod(rpcRequest.getMethodName(), rpcRequest.getParameterTypes());
//                Object invokeResult = method.invoke(implClass.newInstance(), rpcRequest.getArgs());
//                rpcResponse.setData(invokeResult);
//                rpcResponse.setDataType(method.getReturnType());
//                rpcResponse.setMessage("RPC Request success");
//            } catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException |InstantiationException e) {
//                e.printStackTrace();
//                rpcResponse.setMessage(e.getMessage());
//                rpcResponse.setException(e);
//            }
//            ProtocolMessage.Header header = protocolMessage.getHeader();
//            header.setType((byte) ProtocolMessageTypeEnum.RESPONSE.getKey());
//            ProtocolMessage<RpcResponse> rpcResponseProtocolMessage = new ProtocolMessage<>(header, rpcResponse);
//            try {
//                Buffer encode= ProtocolMessageEncoder.encode(rpcResponseProtocolMessage);
//                netSocket.write(encode);
//            } catch (IOException e) {
//                System.out.println("协议消息编码错误");
//                throw new RuntimeException("协议消息编码错误");
//            }
//        });
//    }
//}

////封装 采用装饰者模式解决粘包和半包问题
//public class TcpServerHandler implements Handler<NetSocket> {
//    //逻辑: 拿buffer字节流解码为协议消息对象 protocolMessage
//    // 从protocolMessage得到请求的信息，查本地注册表得到要调用的服务类名
//    // 再根据方法名，参数类型列表 参数列表 调用服务类的实现类的方法
//    //根据方法执行结果，构造Response对象  编码返回响应
//    @Override
//    public void handle(NetSocket netSocket) {
//        TcpBufferHandlerWrapper bufferHandlerWrapper=new TcpBufferHandlerWrapper(buffer -> {
//        });
//        netSocket.handler(bufferHandlerWrapper);
//    }
//}

public class TcpServerHandler implements Handler<NetSocket> {

    @Override
    public void handle(NetSocket netSocket) {
        // 使用我们定义的装饰器
        TcpBufferHandlerWrapper bufferHandlerWrapper = new TcpBufferHandlerWrapper(buffer -> {
            // --- 这里开始就是原本的 handle 逻辑 ---
            // 此时的 buffer 已经是 RecordParser 处理过的、完整的【Header + Body】
            ProtocolMessage<RpcRequest> protocolMessage;
            try {
                protocolMessage = (ProtocolMessage<RpcRequest>) ProtocolMessageDecoder.decode(buffer);
            } catch (IOException e) {
                throw new RuntimeException("协议解码出错");
            }

            RpcRequest rpcRequest = protocolMessage.getBody();
            RpcResponse rpcResponse = new RpcResponse();
            try {
                // 反射调用逻辑
                Class<?> implClass = LocalRegistry.get(rpcRequest.getServiceName());
                Method method = implClass.getMethod(rpcRequest.getMethodName(), rpcRequest.getParameterTypes());
                // 注意：实际生产中建议单例缓存 implClass 的实例，不要每次都 newInstance
                Object invokeResult = method.invoke(implClass.newInstance(), rpcRequest.getArgs());
                rpcResponse.setData(invokeResult);
                rpcResponse.setDataType(method.getReturnType());
                rpcResponse.setMessage("OK");
            } catch (Exception e) {
                e.printStackTrace();
                rpcResponse.setMessage(e.getMessage());
                rpcResponse.setException(e);
            }

            // 构造响应 Header
            ProtocolMessage.Header header = protocolMessage.getHeader();
            header.setType((byte) ProtocolMessageTypeEnum.RESPONSE.getKey());
            ProtocolMessage<RpcResponse> responseProtocolMessage = new ProtocolMessage<>(header, rpcResponse);

            try {
                // 编码并写回
                Buffer encode = ProtocolMessageEncoder.encode(responseProtocolMessage);
                netSocket.write(encode);
            } catch (IOException e) {
                throw new RuntimeException("协议消息编码错误");
            }
        });

        // 监听 Socket 流量
        netSocket.handler(bufferHandlerWrapper);
    }
}