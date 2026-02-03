package com.cong.rpc.core.registry;


import com.cong.rpc.core.RpcApplication;
import com.cong.rpc.core.serializer.Serializer;
import com.cong.rpc.core.serializer.SerializerFactory;
import com.cong.rpc.core.spi.SpiLoader;

/**
 * 注册中心工厂（用于获取注册中心对象）
 *
 * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
 * @learn <a href="https://codefather.cn">编程宝典</a>
 * @from <a href="https://yupi.icu">编程导航知识星球</a>
 */
public class RegistryFactory {

    /**
     * 默认注册中心
     */
    private static volatile Registry  defaultRegistry;

    /**
     * 获取实例
     *
     * @param key
     * @return
     */
    private static Registry getInstance(String key) {
        return SpiLoader.getInstance(Registry.class, key);
    }
    /**
     * 获取默认实例（双检索懒汉式）
     */
    public static Registry getDefaultSerializer() {
        if (defaultRegistry == null) {
            synchronized (SerializerFactory.class) {
                if (defaultRegistry == null) {
                    // 假设默认从配置读取，只在第一次使用时加载
                    String key = RpcApplication.getRpcConfig().getRegistryConfig().getRegistry();
                    defaultRegistry = getInstance(key);
                }
            }
        }
        return defaultRegistry;
    }
    /**
     * 获取默认实例（双检索懒汉式）
     */
    public static Registry getRegistry(String key) {
        if (defaultRegistry == null) {
            synchronized (SerializerFactory.class) {
                if (defaultRegistry == null) {
                    // 假设默认从配置读取，只在第一次使用时加载
                    defaultRegistry = getInstance(key);
                }
            }
        }
        return defaultRegistry;
    }
}

