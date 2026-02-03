package com.cong.rpc.core.server.tcp;

import cn.hutool.core.util.IdUtil;
import com.cong.rpc.core.RpcApplication;
import com.cong.rpc.core.model.RpcRequest;
import com.cong.rpc.core.model.RpcResponse;
import com.cong.rpc.core.model.ServiceMetaInfo;
import com.cong.rpc.core.protocol.*;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.net.NetClient;
import io.vertx.core.net.NetSocket;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

//封装TCP请求
public class VertxTcpClient {

    public static RpcResponse doRequest(RpcRequest rpcRequest, ServiceMetaInfo serviceMetaInfo) throws ExecutionException, InterruptedException {
        Vertx vertx = Vertx.vertx();
        NetClient netClient = vertx.createNetClient();
        CompletableFuture<RpcResponse> rpcResponseFuture = new CompletableFuture<>();
        //异步链接
        netClient.connect(serviceMetaInfo.getServicePort(), serviceMetaInfo.getServiceHost(),result->{
            if(result.succeeded()){
                NetSocket netSocket = result.result();
                //构造消息并发送
                ProtocolMessage<RpcRequest> protocolMessage = new ProtocolMessage<>();
                ProtocolMessage.Header header = new ProtocolMessage.Header();
                header.setMagic(ProtocolConstant.PROTOCOL_MAGIC);
                header.setVersion(ProtocolConstant.PROTOCOL_VERSION);
                header.setSerializer((byte) ProtocolMessageSerializerEnum.getEnumByValue(RpcApplication.getRpcConfig().getSerializer()).getKey());
                header.setType((byte) ProtocolMessageTypeEnum.REQUEST.getKey());
                header.setRequestId(IdUtil.getSnowflakeNextId());
                protocolMessage.setHeader(header);
                protocolMessage.setBody(rpcRequest);
                try {
                    Buffer encodeBuffer = ProtocolMessageEncoder.encode(protocolMessage);
                    netSocket.write(encodeBuffer);
                } catch (IOException e) {
                    System.out.println("协议消息編码错误");
                    throw new RuntimeException("协议消息解码错误");
                }
//                netSocket.handler(buffer -> {
//                    try {
//                        ProtocolMessage<RpcResponse> rpcResponseProtocolMessage= (ProtocolMessage<RpcResponse>) ProtocolMessageDecoder.decode(buffer);
//                        rpcResponseFuture.complete(rpcResponseProtocolMessage.getBody());
//                    } catch (IOException e) {
//                        System.out.println("协议消息解码错误");
//                        throw new RuntimeException(e);
//                    }
//                });
                TcpBufferHandlerWrapper bufferHandlerWrapper =new TcpBufferHandlerWrapper(buffer->{
                   try {
                       ProtocolMessage<RpcResponse> rpcResponseProtocolMessage= (ProtocolMessage<RpcResponse>) ProtocolMessageDecoder.decode(buffer);
                       rpcResponseFuture.complete(rpcResponseProtocolMessage.getBody());
                   } catch (IOException e) {
                       System.out.println("协议解码错误");
                       throw new RuntimeException(e);
                   }
                });
                netSocket.handler(bufferHandlerWrapper);
            }else {
                System.out.println("Failed to connect to TCP server");
            }
        });
        RpcResponse rpcResponse = rpcResponseFuture.get();
        netClient.close();
        return rpcResponse;
    }
}
//        代码是从上往下写的，但执行起来会“跳跃”：
//
//        第一步（同步）：创建 Vertx、NetClient 和 CompletableFuture。
//
//        第二步（发起异步指令）：调用 netClient.connect(...)。
//
//        注意：这一步只是发出了“我要连接”的指令。它不会等连接成功，而是直接跳过大括号里的内容，继续往下走。
//
//        第三步（同步阻塞）：执行 rpcResponseFuture.get()。
//
//        关键点：程序运行到这里会停住。它在等 rpcResponseFuture 被填入结果。此时，主线程（Main Thread）就在这儿“干等”。
//
//        第四步（异步回调 - 连接成功）：在未来的某个时刻，连接成功了，Vert.x 的事件循环线程会“跳进” result -> { ... } 这个大括号里。
//
//        创建 netSocket。
//
//        编码并发送 write(encodeBuffer)。
//
//        注册 netSocket.handler(bufferHandlerWrapper)。
//
//        第五步（异步回调 - 收到数据）：服务器处理完了，把数据发回客户端。
//
//        RecordParser 凑齐了数据包，触发了 TcpBufferHandlerWrapper 内部的逻辑。
//
//        执行 rpcResponseFuture.complete(...)。
//
//        第六步（主线程苏醒）：一旦执行了 complete，原先卡在 get() 那个位置的主线程就会瞬间醒来。
//
//        拿到 rpcResponse。
//
//        执行 netClient.close()。
//
//        最后 return。
