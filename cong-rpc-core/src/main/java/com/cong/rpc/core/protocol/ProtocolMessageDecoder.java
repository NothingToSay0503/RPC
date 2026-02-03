package com.cong.rpc.core.protocol;

import com.cong.rpc.core.model.RpcRequest;
import com.cong.rpc.core.model.RpcResponse;
import com.cong.rpc.core.serializer.Serializer;
import com.cong.rpc.core.serializer.SerializerFactory;
import io.vertx.core.buffer.Buffer;

import java.io.IOException;


public class ProtocolMessageDecoder {
    //自定protocolMessage的顺序: Magic version serializer type status requestId bodyLength 长度分别为8bit 8bit 8bit 8bit 8bit 64bit 32bit
    public static ProtocolMessage<?> decode(Buffer buffer) throws IOException {
        ProtocolMessage.Header header = new ProtocolMessage.Header();
        byte magic=buffer.getByte(0);
        if(magic!=ProtocolConstant.PROTOCOL_MAGIC){
            throw new RuntimeException("消息Magic非法");
        }
        header.setMagic(magic);
        header.setVersion(buffer.getByte(1));
        header.setSerializer(buffer.getByte(2));
        header.setType(buffer.getByte(3));
        header.setStatus(buffer.getByte(4));
        header.setRequestId(buffer.getLong(5));
        header.setBodyLength(buffer.getInt(13));
        byte[] bodyBytes = buffer.getBytes(17,17+header.getBodyLength());
        ProtocolMessageSerializerEnum serializerEnum= ProtocolMessageSerializerEnum.getEnumByKey(header.getSerializer());
        if(serializerEnum == null) {
            throw new RuntimeException("序列化协议不存在");
        }
        Serializer serializer= SerializerFactory.getSerializer(serializerEnum.getValue());
        ProtocolMessageTypeEnum messageTypeEnum= ProtocolMessageTypeEnum.getEnumByKey(header.getType());
        if(messageTypeEnum == null) {
            throw new RuntimeException("序列化消息类型不存在");
        }
        switch (messageTypeEnum){
            case REQUEST:
                RpcRequest rpcRequest=serializer.deserialize(bodyBytes,RpcRequest.class);
                return new ProtocolMessage<>(header,rpcRequest);
            case RESPONSE:
                RpcResponse rpcResponse=serializer.deserialize(bodyBytes,RpcResponse.class);
                return new ProtocolMessage<>(header,rpcResponse);
            case HEART_BEAT:
            case OTHERS:
            default:
                throw new RuntimeException("暂不支持该类型消息");
        }
    }
}
