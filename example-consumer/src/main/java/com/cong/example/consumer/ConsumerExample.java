package com.cong.example.consumer;

import com.cong.rpc.core.RpcApplication;
import com.cong.rpc.core.config.RpcConfig;
import com.cong.rpc.core.untils.ConfigUtils;

/**
 * 简易服务消费者示例
 *
 * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
 * @learn <a href="https://codefather.cn">编程宝典</a>
 * @from <a href="https://yupi.icu">编程导航知识星球</a>
 */
public class ConsumerExample {

    public static void main(String[] args) throws InterruptedException {
        RpcApplication.getRpcConfig();
//        RpcConfig rpc = ConfigUtils.loadConfig(RpcConfig.class, "rpc");
        System.out.println(RpcApplication.getRpcConfig());
        System.out.println("请在 20 秒内修改 resources 目录下的 application.properties 文件并保存...");

        // 3. 延长等待时间，方便你手动去修改文件
        Thread.sleep(10000);
        System.out.println(RpcApplication.getRpcConfig());
    }
}
