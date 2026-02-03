package com.cong.rpc.core.serializer;

import com.cong.rpc.core.RpcApplication;
import com.cong.rpc.core.serializer.hessian.HessianSerializeFactory;
import com.cong.rpc.core.serializer.jdk.JdkSerializer;
import com.cong.rpc.core.serializer.json.JsonSerializer;
import com.cong.rpc.core.serializer.kryo.KryoSerializeFactory;
import com.cong.rpc.core.spi.SpiLoader;

import java.util.HashMap;
import java.util.Map;

public class SerializerFactory {
//    private static final Map<String,Serializer> KEY_SERIALIZERS = new HashMap<String,Serializer>(){
//        {
//            put(SerializerKeys.JDK,new JdkSerializer());
//            put(SerializerKeys.JSON,new JsonSerializer());
//            put(SerializerKeys.HESSIAN,new HessianSerializeFactory());
//            put(SerializerKeys.KRYO,new KryoSerializeFactory());
//        }
//    };
//
//    //默认序列化器
//    private static final Serializer DEFAULT_SERIALIZER=KEY_SERIALIZERS.get(SerializerKeys.JDK);
//
//
//    public static Serializer getInstance(String key){
//        return KEY_SERIALIZERS.getOrDefault(key,DEFAULT_SERIALIZER);
//    }


    //静态代码块，工厂首次加载时就会执行下列静态代码块语句
//    static {
//        SpiLoader.load(Serializer.class);
//    }
//    //默认序列化器
//    private static final Serializer DEFAULT_SERIALIZER=new JdkSerializer();
//
//
//    public static Serializer getInstance(String key){
//        return SpiLoader.getInstance(Serializer.class, key);
//    }

    //懒加载
    /**
     * 默认序列化器
     * 使用 volatile 保证多线程可见性
     */
    private static volatile Serializer defaultSerializer;

    /**
     * 获取实例（懒加载）
     */
    private static Serializer getInstance(String key) {
        return SpiLoader.getInstance(Serializer.class, key);
    }

    /**
     * 获取默认实例（双检索懒汉式）
     */
    public static Serializer getDefaultSerializer() {
        if (defaultSerializer == null) {
            synchronized (SerializerFactory.class) {
                if (defaultSerializer == null) {
                    // 假设默认从配置读取，只在第一次使用时加载
                    String key = RpcApplication.getRpcConfig().getSerializer();
                    defaultSerializer = getInstance(key);
                }
            }
        }
        return defaultSerializer;
    }
    public static Serializer getSerializer(String key) {
        if (defaultSerializer == null) {
            synchronized (SerializerFactory.class) {
                if (defaultSerializer == null) {
                    defaultSerializer = getInstance(key);
                }
            }
        }
        return defaultSerializer;
    }
}


