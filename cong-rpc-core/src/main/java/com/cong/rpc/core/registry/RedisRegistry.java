package com.cong.rpc.core.registry;//package com.cong.rpc.core.registry;
//
//import com.cong.rpc.core.config.RegistryConfig;
//import com.cong.rpc.core.model.ServiceMetaInfo;
//import io.etcd.jetcd.Client;
//import io.etcd.jetcd.KV;
//import io.etcd.jetcd.Lease;
//import io.etcd.jetcd.Watch;
//import io.etcd.jetcd.support.CloseableClient;
//import org.redisson.Redisson;
//import org.redisson.api.RBucket;
//import org.redisson.api.RedissonClient;
//import org.redisson.config.Config;
//
//import java.util.Collections;
//import java.util.List;
//import java.util.Map;
//import java.util.Set;
//import java.util.concurrent.ConcurrentHashMap;
//import java.util.concurrent.CopyOnWriteArrayList;
//import java.util.concurrent.TimeUnit;
//
//public class RedisRegistry implements Registry {
//    private RedissonClient redissonClient;
//    private static final String REDIS_ROOT_PATH = "/rpc/";
//
//    /**
//     * 本地注册节点 Key 集合（用于心跳续期）
//     */
//    private final Set<String> localRegisterNodeKeySet = ConcurrentHashMap.newKeySet();
//
//    /**
//     * 本地缓存
//     */
//    private final RegistryServiceCache registryServiceCache = RegistryServiceCache.getInstance();
//    /**
//     * 观察者列表
//     */
//    private final List<RegistryChangeListener> listeners = new CopyOnWriteArrayList<>();
//
//    /**
//     * 注册监听器
//     */
//    public void addListener(RegistryChangeListener listener) {
//        this.listeners.add(listener);
//    }
//    @Override
//    public void init(RegistryConfig registryConfig) {
//        Config config = new Config();
//        System.out.println(registryConfig.toString());
//        // 使用你 RegistryConfig 里的地址
//        config.useSingleServer()
//                .setAddress("redis://" + registryConfig.getAddress())
//                .setTimeout(registryConfig.getTimeout().intValue());
//
//        redissonClient = Redisson.create(config);
//        String registerKey =REDIS_ROOT_PATH;
//        // 使用 RBucket 存储
//        RBucket<String> bucket = redissonClient.getBucket(registerKey);
//        // 设置 30 秒过期（模拟 Etcd 租约）
//        bucket.set(REDIS_ROOT_PATH, 30, TimeUnit.SECONDS);
//        // 添加到本地缓存，用于心跳续期
//        localRegisterNodeKeySet.add(registerKey);
//        System.out.println("和redis成功建立通信");
//    }
//
//    @Override
//    public void register(ServiceMetaInfo serviceMetaInfo) throws Exception {
//
//    }
//
//    @Override
//    public void unRegister(ServiceMetaInfo serviceMetaInfo) {
//
//    }
//
//    @Override
//    public List<ServiceMetaInfo> serviceDiscovery(String serviceKey) {
//        return Collections.emptyList();
//    }
//
//    @Override
//    public void destroy() {
//
//    }
//
//    @Override
//    public void heartBeat() {
//
//    }
//
//    @Override
//    public void watch(String serviceKey) {
//
//    }
//}


//import cn.hutool.core.collection.CollUtil;
//import cn.hutool.cron.CronUtil;
//import cn.hutool.cron.task.Task;
//import com.cong.rpc.core.config.RegistryConfig;
//import com.cong.rpc.core.model.ServiceMetaInfo;
//import org.redisson.Redisson;
//import org.redisson.api.RBucket;
//import org.redisson.api.RedissonClient;
//import org.redisson.codec.JsonJacksonCodec;
//import org.redisson.config.Config;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Set;
//import java.util.concurrent.ConcurrentHashMap;
//import java.util.concurrent.TimeUnit;
//
//public class RedisRegistry implements Registry {
//
//    private RedissonClient redissonClient;
//
//    /**
//     * 根路径
//     */
//    private static final String REDIS_ROOT_PATH = "/rpc/";
//
//    /**
//     * 本地注册节点 Key 集合（用于心跳续期）
//     */
//    private final Set<String> localRegisterNodeKeySet = ConcurrentHashMap.newKeySet();
//
//    /**
//     * 本地缓存
//     */
//    private final RegistryServiceCache registryServiceCache = RegistryServiceCache.getInstance();
//
//    @Override
//    public void init(RegistryConfig registryConfig) {
//        Config config = new Config();
//        config.useSingleServer()
//                .setAddress("redis://" + registryConfig.getAddress())
//                .setTimeout(registryConfig.getTimeout().intValue());
//        config.setCodec(new JsonJacksonCodec());
//        redissonClient = Redisson.create(config);
//        // 启动心跳定时任务
//        heartBeat();
//    }
//
//    @Override
//    public void register(ServiceMetaInfo serviceMetaInfo) {
//        String registerKey = REDIS_ROOT_PATH + serviceMetaInfo.getServiceNodeKey();
//        // 使用 RBucket 存储
//        RBucket<ServiceMetaInfo> bucket = redissonClient.getBucket(registerKey);
//        // 设置 30 秒过期（模拟 Etcd 租约）
//        bucket.set(serviceMetaInfo, 30, TimeUnit.SECONDS);
//
//        // 添加到本地缓存，用于心跳续期
//        localRegisterNodeKeySet.add(registerKey);
//    }
//
//    @Override
//    public void unRegister(ServiceMetaInfo serviceMetaInfo) {
//        String registerKey = REDIS_ROOT_PATH + serviceMetaInfo.getServiceNodeKey();
//        redissonClient.getBucket(registerKey).delete();
//        // 从本地续期列表移除
//        localRegisterNodeKeySet.remove(registerKey);
//    }
//
//    @Override
//    public List<ServiceMetaInfo> serviceDiscovery(String serviceKey) {
//        // 1. 优先查本地缓存
//        List<ServiceMetaInfo> cachedList = registryServiceCache.readCache(serviceKey);
//        if (!CollUtil.isEmpty(cachedList)) {
//            return cachedList;
//        }
//
//        // 2. 查 Redis
//        // 注意：Redis 查找前缀通常使用 keys 或 scan
//        String searchPattern = REDIS_ROOT_PATH + serviceKey + "/*";
//        Iterable<String> keys = redissonClient.getKeys().getKeysByPattern(searchPattern);
//
//        List<ServiceMetaInfo> serviceMetaInfos = new ArrayList<>();
//        for (String key : keys) {
//            ServiceMetaInfo info = redissonClient.<ServiceMetaInfo>getBucket(key).get();
//            serviceMetaInfos.add(info);
//        }
//
//        // 3. 写入缓存并开启监听
//        registryServiceCache.writeCache(serviceKey, serviceMetaInfos);
//        return serviceMetaInfos;
//    }
//
//    @Override
//    public void heartBeat() {
//        // 使用 Hutool Cron 每 10 秒续期一次
//        CronUtil.schedule("*/10 * * * * *", (Task) () -> {
//            for (String key : localRegisterNodeKeySet) {
//                RBucket<ServiceMetaInfo> bucket = redissonClient.getBucket(key);
//                // 如果节点还在，重新设置过期时间为 30 秒
//                if (bucket.isExists()) {
//                    bucket.expire(30, TimeUnit.SECONDS);
//                }
//            }
//        });
//        CronUtil.setMatchSecond(true);
//        CronUtil.start();
//    }
//
//    @Override
//    public void watch(String serviceKey) {
//        // TODO: Redis 的 Watch 通常建议使用 Pub/Sub 机制实现，稍后详细讲解
//    }
//
//    @Override
//    public void destroy() {
//        // 下线所有节点
//        for (String key : localRegisterNodeKeySet) {
//            redissonClient.getBucket(key).delete();
//        }
//        if (redissonClient != null) {
//            redissonClient.shutdown();
//        }
//    }
//}





import cn.hutool.core.collection.CollUtil;
import cn.hutool.cron.CronUtil;
import cn.hutool.cron.task.Task;
import com.alibaba.fastjson.JSON; // 建议用你项目里已有的 fastjson 或 jackson
import com.cong.rpc.core.config.RegistryConfig;
import com.cong.rpc.core.model.ServiceMetaInfo;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class RedisRegistry implements Registry {

    private JedisPool jedisPool;

    private static final String REDIS_ROOT_PATH = "/rpc/";

    private final Set<String> localRegisterNodeKeySet = ConcurrentHashMap.newKeySet();

    private final RegistryServiceCache registryServiceCache = RegistryServiceCache.getInstance();

    @Override
    public void init(RegistryConfig registryConfig) {
        // 1. 初始化连接池配置
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(20); // 最大连接数
        poolConfig.setMaxIdle(10);  // 最大空闲数

        // 2. 解析地址，Jedis 地址不需要 redis:// 前缀，只需 host 和 port
        String address = registryConfig.getAddress();
        String host = "127.0.0.1";
        int port = 6379;
        try {
            String[] parts = address.split(":");
            host = parts[0];
            port = Integer.parseInt(parts[1]);
        } catch (Exception e) {
            // 解析失败使用默认值
        }

        this.jedisPool = new JedisPool(poolConfig, host, port, registryConfig.getTimeout().intValue());

        // 启动心跳定时任务
        heartBeat();
    }

    @Override
    public void register(ServiceMetaInfo serviceMetaInfo) {
        String registerKey = REDIS_ROOT_PATH + serviceMetaInfo.getServiceNodeKey();
        try (Jedis jedis = jedisPool.getResource()) {
            // 将对象序列化为 JSON 字符串
            String value = JSON.toJSONString(serviceMetaInfo);
            // SETEX 命令：设置值及过期时间（30秒）
            jedis.setex(registerKey, 30, value);

            localRegisterNodeKeySet.add(registerKey);
        }
    }

    @Override
    public void unRegister(ServiceMetaInfo serviceMetaInfo) {
        String registerKey = REDIS_ROOT_PATH + serviceMetaInfo.getServiceNodeKey();
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.del(registerKey);
            localRegisterNodeKeySet.remove(registerKey);
        }
    }

    @Override
    public List<ServiceMetaInfo> serviceDiscovery(String serviceKey) {
        // 1. 优先查本地缓存
        List<ServiceMetaInfo> cachedList = registryServiceCache.readCache(serviceKey);
        if (!CollUtil.isEmpty(cachedList)) {
            return cachedList;
        }

        // 2. 查 Redis
        List<ServiceMetaInfo> serviceMetaInfos = new ArrayList<>();
        try (Jedis jedis = jedisPool.getResource()) {
            // 匹配模式：/rpc/serviceName:*
            String searchPattern = REDIS_ROOT_PATH + serviceKey + "/*";
            Set<String> keys = jedis.keys(searchPattern);

            if (CollUtil.isNotEmpty(keys)) {
                for (String key : keys) {
                    String value = jedis.get(key);
                    ServiceMetaInfo info = JSON.parseObject(value, ServiceMetaInfo.class);
                    serviceMetaInfos.add(info);
                }
            }
        }

        // 3. 写入缓存
        registryServiceCache.writeCache(serviceKey, serviceMetaInfos);
        return serviceMetaInfos;
    }

    @Override
    public void heartBeat() {
        CronUtil.schedule("*/10 * * * * *", (Task) () -> {
            try (Jedis jedis = jedisPool.getResource()) {
                for (String key : localRegisterNodeKeySet) {
                    // 续期：直接重置过期时间
                    if (jedis.exists(key)) {
                        jedis.expire(key, 30);
                    }
                }
            }
        });
        CronUtil.setMatchSecond(true);
        CronUtil.start();
    }

    @Override
    public void watch(String serviceKey) {
        // TODO: Jedis 的 Watch 可以使用 psubscribe 开启一个独立线程监听
    }

    @Override
    public void destroy() {
        // 1. 下线所有节点
        try (Jedis jedis = jedisPool.getResource()) {
            for (String key : localRegisterNodeKeySet) {
                jedis.del(key);
            }
        }
        // 2. 关闭连接池
        if (jedisPool != null) {
            jedisPool.close();
        }
    }
}