package com.cong.rpc.core.protocol;
import com.cong.rpc.core.serializer.Serializer;
import com.cong.rpc.core.serializer.SerializerFactory;
import io.vertx.core.buffer.Buffer;

import java.io.IOException;

public class ProtocolMessageEncoder {

    /**
     * 编码
     *
     * @param protocolMessage
     * 传入的ProtocolMessage对象中的header中的length属性无需set，会根据body及其他属性长度自动设置为正确值
     * @return
     * @throws IOException
     */
    //自定protocolMessage的顺序: Magic version serializer type status requestId bodyLength 长度分别为8bit 8bit 8bit 8bit 8bit 64bit 32bit
    public static Buffer encode(ProtocolMessage<?> protocolMessage) throws IOException {
        if(protocolMessage == null || protocolMessage.getHeader() == null) {
            return Buffer.buffer();
        }
        ProtocolMessage.Header header = protocolMessage.getHeader();
        Buffer buffer = Buffer.buffer();
        buffer.appendByte(header.getMagic());
        buffer.appendByte(header.getVersion());
        buffer.appendByte(header.getSerializer());
        buffer.appendByte(header.getType());
        buffer.appendByte(header.getStatus());
        buffer.appendLong(header.getRequestId());
        ProtocolMessageSerializerEnum serializerEnum=ProtocolMessageSerializerEnum.getEnumByKey(header.getSerializer());
        if(serializerEnum == null) {
            throw new RuntimeException("序列化协议不存在");
        }
        Serializer serializer= SerializerFactory.getSerializer(serializerEnum.getValue());
        byte[] bodyBytes =serializer.serialize(protocolMessage.getBody());
        buffer.appendInt(bodyBytes.length);
        buffer.appendBytes(bodyBytes);
        return buffer;
    }


//    public static Buffer encode(ProtocolMessage<?> protocolMessage) throws IOException {
//        if (protocolMessage == null || protocolMessage.getHeader() == null) {
//            return Buffer.buffer();
//        }
//        ProtocolMessage.Header header = protocolMessage.getHeader();
//        // 依次向缓冲区写入字节
//        Buffer buffer = Buffer.buffer();
//        buffer.appendByte(header.getMagic());
//        buffer.appendByte(header.getVersion());
//        buffer.appendByte(header.getSerializer());
//        buffer.appendByte(header.getType());
//        buffer.appendByte(header.getStatus());
//        buffer.appendLong(header.getRequestId());
//        // 获取序列化器
//        ProtocolMessageSerializerEnum serializerEnum = ProtocolMessageSerializerEnum.getEnumByKey(header.getSerializer());
//        if (serializerEnum == null) {
//            throw new RuntimeException("序列化协议不存在");
//        }
//        Serializer serializer = SerializerFactory.getSerializer(serializerEnum.getValue());
//        byte[] bodyBytes = serializer.serialize(protocolMessage.getBody());
//        // 写入 body 长度和数据
//        buffer.appendInt(bodyBytes.length);
//        buffer.appendBytes(bodyBytes);
//        return buffer;
//    }



}

