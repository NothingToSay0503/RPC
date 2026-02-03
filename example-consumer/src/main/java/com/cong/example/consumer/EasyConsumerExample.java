package com.cong.example.consumer;


import com.cong.example.model.User;
import com.cong.example.service.UserService;
import com.cong.rpc.core.RpcApplication;
import com.cong.rpc.core.config.RpcConfig;
import com.cong.rpc.core.proxy.ProxyFactory;
import com.cong.rpc.core.proxy.jdk.ServiceProxyFactory;
import com.cong.rpc.core.untils.ConfigUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * 简易服务消费者示例
 *
 * @author cong
 * @date 2024/03/07
 */
@Slf4j
public class EasyConsumerExample {
    public static void main(String[] args) throws InterruptedException {
        // 1. 初始化框架
        RpcApplication.getRpcConfig();
        UserService userService = ServiceProxyFactory.getProxy(UserService.class);
        User user = new User();
        user.setName("测试Watch");

        // 2. 第一次调用：此时会触发 serviceDiscovery，从 Etcd 获取并开启 Watch，然后存入缓存
        System.out.println("--- 第一次调用（预期：查 Etcd 并开启 Watch） ---");
        System.out.println("结果：" + userService.getUser(user).getName());

        // 3. 第二次调用：此时应该直接走缓存
        System.out.println("--- 第二次调用（预期：直接走本地缓存） ---");
        System.out.println("结果：" + userService.getUser(user).getName());

        // 4. 关键点：暂停程序，给你时间去操作 Provider
        System.out.println("-------------------------------------------------------");
        System.out.println("请在 20 秒内去手动【停掉】Provider 进程，或者【启动一个新的】Provider 实例...");
        System.out.println("-------------------------------------------------------");

        Thread.sleep(10000); // 等待 20 秒

        // 5. 第三次调用：如果 Watch 正常工作，此时缓存已被清理，应该重新查 Etcd
        System.out.println("--- 第三次调用（预期：因为节点变动，缓存已清，重新查 Etcd） ---");
        User result = userService.getUser(user);
        if (result != null) {
            System.out.println("结果：" + result.getName());
        } else {
            System.out.println("调用失败（如果是下线了所有节点，这是正常的）");
        }
    }
}
//public class EasyConsumerExample {
//
//    public static void main(String[] args) {
////         静态代理
////        UserService userService = new UserServiceProxy();
////        ServiceProxyFactory serviceProxyFactory = new ServiceProxyFactory();
//        // 动态代理
//        RpcApplication.getRpcConfig();
//        UserService userService = ServiceProxyFactory.getProxy(UserService.class);
//        User user = new User();
//        user.setName("我是聪！！！！");
//        // 调用
//        for (int i = 0; i < 10; i++) {
//            User newUser = userService.getUser(user);
//            if (newUser != null) {
//                System.out.println("我是name啊"+newUser.getName());
//            } else {
//                System.out.println("user == null");
//            }
//        }
////        RpcConfig rpcConfig = ConfigUtils.loadConfig(RpcConfig.class,"rpc");
////        System.out.println(rpcConfig);
//    }
//}
