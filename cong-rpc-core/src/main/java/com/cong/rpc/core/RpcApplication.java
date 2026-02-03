package com.cong.rpc.core;

import com.cong.rpc.core.config.RegistryConfig;
import com.cong.rpc.core.config.RpcConfig;
import com.cong.rpc.core.constant.RpcConstant;
import com.cong.rpc.core.registry.Registry;
import com.cong.rpc.core.registry.RegistryFactory;
import com.cong.rpc.core.untils.ConfigUtils;
import lombok.extern.slf4j.Slf4j;


/**
 * RPC 框架应用
 * 相当于 holder，存放了项目全局用到的变量。双检锁单例模式实现
 *
 * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
 * @learn <a href="https://codefather.cn">程序员鱼皮的编程宝典</a>
 * @from <a href="https://yupi.icu">编程导航知识星球</a>
 */
@Slf4j
public class RpcApplication {
    private static volatile RpcConfig rpcConfig;
    /**
     * 框架初始化，支持传入自定义配置
     *
     * @param newRpcConfig
     */
    private static void init(RpcConfig newRpcConfig) {
        if (rpcConfig != null) {
            return;
        }
        RpcApplication.rpcConfig = newRpcConfig;
        System.out.println("RpcConfig init:加载RpcConfig对象");
        System.out.println("RpcConfig配置:"+rpcConfig.toString());
        RegistryConfig registryConfig =  rpcConfig.getRegistryConfig();
        System.out.println("registryConfig:"+registryConfig.toString());
        System.out.println("得到RpcConfig中的RegistryConfig对象，准备根据RegistryConfig对象属性加载Registry对象");
        Registry registry= RegistryFactory.getRegistry(registryConfig.getRegistry());
        System.out.println("Registry init:加载Registry对象");
        System.out.println(registryConfig.toString());
        registry.init(registryConfig);
        ConfigUtils.watchConfig(rpcConfig, "rpc", "");

        Runtime.getRuntime().addShutdownHook(new Thread(registry::destroy));
    }
    //初始化，从applicaiton.properties读取RpcConfig配置
    private static void init(){
        System.out.println("RpcApplication init:加载RpcApplication");
        RpcConfig newRpcConfig;
        try{
            newRpcConfig=ConfigUtils.loadConfig(RpcConfig.class, RpcConstant.DEFAULT_CONFIG_PREFIX);
        }catch (Exception e){
            System.out.println("读取RpcConfig配置文件出错,采用默认值");
            newRpcConfig=new RpcConfig();
        }
        init(newRpcConfig);
    }
//采用单例模式，采用锁机制+双检查，支持在获取配置时才加载RpcConfig(懒加载)
    public static RpcConfig getRpcConfig() {
        if(rpcConfig==null){
            synchronized (RpcApplication.class) {
                if(rpcConfig==null){
                    init();
                }
            }
        }
        return rpcConfig;
    }
    //用户自定义配置的初始化方法
    public static RpcConfig getRpcConfig(RpcConfig customConfig) {
        if(rpcConfig==null){
            synchronized (RpcApplication.class) {
                if(rpcConfig==null){
                    init(customConfig);
                }
            }
        }else System.out.println("Rpc 框架已初始化，忽略手动指定的配置");
        return rpcConfig;
    }
}
