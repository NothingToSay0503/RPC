package com.cong.example.provider;

import com.cong.example.service.UserService;
import com.cong.rpc.core.RpcApplication;
import com.cong.rpc.core.config.RegistryConfig;
import com.cong.rpc.core.config.RpcConfig;
import com.cong.rpc.core.model.ServiceMetaInfo;
import com.cong.rpc.core.registry.LocalRegistry;
import com.cong.rpc.core.registry.Registry;
import com.cong.rpc.core.registry.RegistryFactory;
import com.cong.rpc.core.server.HttpServer;
import com.cong.rpc.core.server.VertxHttpServer;
import com.cong.rpc.core.server.tcp.VertxTcpServer;

/**
 * 简易服务消费者示例
 *
 * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
 * @learn <a href="https://codefather.cn">编程宝典</a>
 * @from <a href="https://yupi.icu">编程导航知识星球</a>
 */
public class ProviderExample {

    public static void main(String[] args) throws Exception {
        RpcApplication.getRpcConfig();
        RpcConfig rpcConfig=RpcApplication.getRpcConfig();
        registerService(rpcConfig);
//        RegistryConfig registryConfig=rpcConfig.getRegistryConfig();
//        Registry registry= RegistryFactory.getRegistry(registryConfig.getRegistry());
//
//
//        ServiceMetaInfo serviceMetaInfo=new ServiceMetaInfo();
//        String serviceName=UserService.class.getName();
//        serviceMetaInfo.setServiceName(serviceName);
//        serviceMetaInfo.setServiceHost(rpcConfig.getServerHost());
//        serviceMetaInfo.setServicePort(rpcConfig.getServerPort());
//        registry.register(serviceMetaInfo);
//        LocalRegistry.register(UserService.class.getName(),UserServiceImpl.class);


//        HttpServer httpServer=new VertxHttpServer();
//        httpServer.doStart(RpcApplication.getRpcConfig().getServerPort());
        VertxTcpServer vertxTcpServer = new VertxTcpServer();
        vertxTcpServer.doStart(RpcApplication.getRpcConfig().getServerPort());
    }
    public static void registerService(RpcConfig rpcConfig) throws Exception {
        RegistryConfig registryConfig=rpcConfig.getRegistryConfig();
        Registry registry= RegistryFactory.getRegistry(registryConfig.getRegistry());
        ServiceMetaInfo serviceMetaInfo=new ServiceMetaInfo();
        String serviceName=UserService.class.getName();
        serviceMetaInfo.setServiceName(serviceName);
        serviceMetaInfo.setServiceHost(rpcConfig.getServerHost());
        serviceMetaInfo.setServicePort(rpcConfig.getServerPort());
        registry.register(serviceMetaInfo);
        LocalRegistry.register(UserService.class.getName(),UserServiceImpl.class);
    }
}
