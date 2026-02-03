//package com.cong.rpc.core.registry;
//
//import io.etcd.jetcd.ByteSequence;
//import io.etcd.jetcd.Client;
//import io.etcd.jetcd.KV;
//import io.etcd.jetcd.kv.GetResponse;
//
//import java.util.concurrent.CompletableFuture;
//import java.util.concurrent.ExecutionException;
//
//public class EtcdRegistry implements Registry {
//
//    public static void main(String[] args) throws ExecutionException, InterruptedException {
//        // create client using endpoints
//        Client client = Client.builder().endpoints("http://localhost:2379")
//                .build();
//
//        KV kvClient = client.getKVClient();
//        ByteSequence key = ByteSequence.from("test_key".getBytes());
//        ByteSequence value = ByteSequence.from("test_value".getBytes());
//
//        // put the key-value
//        kvClient.put(key, value).get();
//
//        // get the CompletableFuture
//        CompletableFuture<GetResponse> getFuture = kvClient.get(key);
//
//        // get the value from CompletableFuture
//        GetResponse response = getFuture.get();
//
//        // delete the key
////        kvClient.delete(key).get();
//    }
//}

package com.cong.rpc.core.registry;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.cron.CronUtil;
import cn.hutool.cron.task.Task;
import cn.hutool.json.JSONUtil;
import com.cong.rpc.core.config.RegistryConfig;
import com.cong.rpc.core.model.ServiceMetaInfo;
import io.etcd.jetcd.*;
import io.etcd.jetcd.lease.LeaseKeepAliveResponse;
import io.etcd.jetcd.options.GetOption;
import io.etcd.jetcd.options.PutOption;
import io.etcd.jetcd.options.WatchOption;
import io.etcd.jetcd.support.CloseableClient;
import io.etcd.jetcd.watch.WatchEvent;
import io.grpc.stub.StreamObserver;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

//public class EtcdRegistry implements Registry {
//
//    private Client client;
//
//    private KV kvClient;
//
//    private Lease leaseClient;
//    /**
//     * 本机注册的节点 key 集合（用于维护续期）
//     */
//    private final Map<String,Long> localRegisterNodeKeyMap = new ConcurrentHashMap<>();
//
//    /**
//     * 根节点
//     */
//    private static final String ETCD_ROOT_PATH = "/rpc/";
//
//    @Override
//    public void init(RegistryConfig registryConfig) {
//        //根据registryConfig的注册中心地址进行创建通信客户端
//        System.out.println("EtcdRegistry init:根据registryConfig和注册中心建立链接");
//        client = Client.builder().endpoints(registryConfig.getAddress()).connectTimeout(Duration.ofMillis(registryConfig.getTimeout())).build();
//        kvClient = client.getKVClient();
//        leaseClient = client.getLeaseClient();
//        heartBeat();
//    }
//
//    @Override
//    public void register(ServiceMetaInfo serviceMetaInfo)  {
//        //创建leave客户端 用于管理etcd的租约机制 租约到期自动删除键值对 可以创建 获取 续约 撤销租约
//        Lease leaseClient = client.getLeaseClient();
//        long leaseId= 0;
//        try {
//            leaseId = leaseClient.grant(30).get().getID();
//        //以整体服务前缀+具体的服务为Key  拼接后为/rpc/userService:1.0/127.0.0.1:8081
//        String registerKey = ETCD_ROOT_PATH+serviceMetaInfo.getServiceNodeKe();
//        ByteSequence key= ByteSequence.from(registerKey, StandardCharsets.UTF_8);
//        ByteSequence value=ByteSequence.from(JSONUtil.toJsonStr(serviceMetaInfo), StandardCharsets.UTF_8);
//
//        //将键值对与租约关联
//        PutOption option = PutOption.builder().withLeaseId(leaseId).build();
//        kvClient.put(key,value,option).get();
//            localRegisterNodeKeyMap.put(registerKey,leaseId);
//        } catch (InterruptedException | RuntimeException | ExecutionException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    @Override
//    public void unRegister(ServiceMetaInfo serviceMetaInfo) {
//        try {
//            kvClient.delete(ByteSequence.from(ETCD_ROOT_PATH+serviceMetaInfo.getServiceNodeKe(), StandardCharsets.UTF_8)).get();
//            localRegisterNodeKeyMap.remove(ETCD_ROOT_PATH+serviceMetaInfo.getServiceNodeKe());
//
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        } catch (ExecutionException e) {
//            throw new RuntimeException(e);
//        }
//    }
//    /**
//     * @param serviceKey
//     * 传入的应该是ServieMetaInfo.getServiceKey()
//     *
//     */
//    @Override
//    public List<ServiceMetaInfo> serviceDiscovery(String serviceKey) {
//        //前缀搜索，比如要找 userService，则/rpc/userService:1.0/127.0.0.1:8081和/rpc/userService:1.0/127.0.0.2/8099都要找出来
//        //searchPrefix= /rpc/userService:1.0/
//        String searchPrefix = ETCD_ROOT_PATH+serviceKey+"/";
//        System.out.println("searchPrefix "+searchPrefix);
//        try{
//            GetOption getOption = GetOption.builder().isPrefix(true).build();
//            List<KeyValue> keyValues=kvClient.get(ByteSequence.from(searchPrefix,StandardCharsets.UTF_8),getOption).get().getKvs();
//            return keyValues.stream().map(keyValue -> {
//                String value = keyValue.getValue().toString(StandardCharsets.UTF_8);
//                return JSONUtil.toBean(value, ServiceMetaInfo.class);
//            }).collect(Collectors.toList());
//        } catch (Exception e) {
//            throw new RuntimeException("获取服务列表失败",e);
//        }
//    }
//
//    @Override
//    public void destroy() {
//        System.out.println("当前节点下线");
//        if(kvClient != null) {
//            kvClient.close();
//        }
//        if(client != null) {
//            client.close();
//        }
//    }
//@Override
//public void heartBeat() {
//    CronUtil.schedule("*/10 * * * * *", new Task() {
//        @Override
//        public void execute() {
//            for(Map.Entry<String, Long> entry : localRegisterNodeKeyMap.entrySet()){
//                String registerKey = entry.getKey();
//                Long leaseId=localRegisterNodeKeyMap.get(registerKey);
//                try {
//                    leaseClient.keepAliveOnce(leaseId);
//                    System.out.println("节点: "+registerKey+" 续约成功,leaseId: "+leaseId);
//                }catch (Exception e) {
//                    throw new RuntimeException("节点: "+registerKey +"续约失败",e);
//                }
////                try {
////                    List<KeyValue> keyValues=kvClient.get(ByteSequence.from(key,StandardCharsets.UTF_8)).get().getKvs();
////                    if(CollUtil.isEmpty(keyValues)) {
////                        continue;
////                    }
////                    KeyValue keyValue=keyValues.get(0);
////                    String value = keyValue.getValue().toString(StandardCharsets.UTF_8);
////                    ServiceMetaInfo serviceMetaInfo=JSONUtil.toBean(value, ServiceMetaInfo.class);
////                    register(serviceMetaInfo);
////                } catch (InterruptedException |ExecutionException e) {
////                    throw new RuntimeException(e);
////                }
//            }
//        }
//    });
//    CronUtil.setMatchSecond(true);
//    CronUtil.start();
//}
//}


public class EtcdRegistry implements Registry {

    private Client client;

    private KV kvClient;

    private Lease leaseClient;

    private Watch watchClient;


    private final Map<String, CloseableClient> leaseKeepAliveClientMap = new ConcurrentHashMap<>();
    private final RegistryServiceCache registryServiceCache = RegistryServiceCache.getInstance();
    private final Set<String> watchingKeys = ConcurrentHashMap.newKeySet();
    /**
     * 观察者列表
     */
    private final List<RegistryChangeListener> listeners = new CopyOnWriteArrayList<>();

    /**
     * 注册监听器
     */
    public void addListener(RegistryChangeListener listener) {
        this.listeners.add(listener);
    }
    /**
     * 本机注册的节点 key 集合（用于维护续期）
     */

    /**
     * 根节点
     */
    private static final String ETCD_ROOT_PATH = "/rpc/";

    @Override
    public void init(RegistryConfig registryConfig) {
        //根据registryConfig的注册中心地址进行创建通信客户端
        System.out.println("EtcdRegistry init:根据registryConfig和注册中心建立链接");
        client = Client.builder().endpoints(registryConfig.getAddress()).connectTimeout(Duration.ofMillis(registryConfig.getTimeout())).build();
        kvClient = client.getKVClient();
        leaseClient = client.getLeaseClient();
        this.addListener(new CacheClearListener());
//        heartBeat();
    }

    @Override
    public void register(ServiceMetaInfo serviceMetaInfo)  {
        //创建leave客户端 用于管理etcd的租约机制 租约到期自动删除键值对 可以创建 获取 续约 撤销租约
        Lease leaseClient = client.getLeaseClient();
        long leaseId= 0;
        try {
            leaseId = leaseClient.grant(30).get().getID();
            //以整体服务前缀+具体的服务为Key  拼接后为/rpc/userService:1.0/127.0.0.1:8081
            String registerKey = ETCD_ROOT_PATH+serviceMetaInfo.getServiceNodeKey();
            ByteSequence key= ByteSequence.from(registerKey, StandardCharsets.UTF_8);
            ByteSequence value=ByteSequence.from(JSONUtil.toJsonStr(serviceMetaInfo), StandardCharsets.UTF_8);
            //将键值对与租约关联
            PutOption option = PutOption.builder().withLeaseId(leaseId).build();
            kvClient.put(key,value,option).get();
            CloseableClient keepAliveClient=leaseClient.keepAlive(leaseId, new StreamObserver<LeaseKeepAliveResponse>() {
                @Override
                public void onNext(LeaseKeepAliveResponse leaseKeepAliveResponse) {
                    System.out.println("续约成功:"+registerKey);
                }

                @Override
                public void onError(Throwable throwable) {
                    System.out.println("续约失败:"+registerKey);

                }

                @Override
                public void onCompleted() {
                    System.out.println("续约流关闭:"+registerKey);
                }
            });
            leaseKeepAliveClientMap.put(registerKey,keepAliveClient);
        } catch (InterruptedException | RuntimeException | ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void unRegister(ServiceMetaInfo serviceMetaInfo) {
        try {
            CloseableClient closeableClient = leaseKeepAliveClientMap.get(ETCD_ROOT_PATH + serviceMetaInfo.getServiceNodeKey());
            if(closeableClient != null) {
                closeableClient.close();
                leaseKeepAliveClientMap.remove(ETCD_ROOT_PATH + serviceMetaInfo.getServiceNodeKey());
            }
            kvClient.delete(ByteSequence.from(ETCD_ROOT_PATH+serviceMetaInfo.getServiceNodeKey(), StandardCharsets.UTF_8)).get();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
    /**
     * @param serviceKey
     * 传入的应该是ServieMetaInfo.getServiceKey()
     *
     */
    @Override
    public List<ServiceMetaInfo> serviceDiscovery(String serviceKey) {
        //前缀搜索，比如要找 userService，则/rpc/userService:1.0/127.0.0.1:8081和/rpc/userService:1.0/127.0.0.2/8099都要找出来
        //searchPrefix= /rpc/userService:1.0/
        String searchPrefix = ETCD_ROOT_PATH+serviceKey+"/";
        System.out.println("searchPrefix "+searchPrefix);

        List<ServiceMetaInfo> cachedServiceMetaInfoList = registryServiceCache.readCache(searchPrefix);
        if(!CollUtil.isEmpty(cachedServiceMetaInfoList)) {
            System.out.println("从缓存中读取到了服务列表");
            return cachedServiceMetaInfoList;
        }
        try{
            GetOption getOption = GetOption.builder().isPrefix(true).build();
            List<KeyValue> keyValues=kvClient.get(ByteSequence.from(searchPrefix,StandardCharsets.UTF_8),getOption).get().getKvs();
            List<ServiceMetaInfo> collect = keyValues.stream().map(keyValue -> {
                String value = keyValue.getValue().toString(StandardCharsets.UTF_8);
                return JSONUtil.toBean(value, ServiceMetaInfo.class);
            }).collect(Collectors.toList());
            registryServiceCache.writeCache(searchPrefix,collect);
            this.watch(searchPrefix);
            return collect;
        } catch (Exception e) {
            throw new RuntimeException("获取服务列表失败",e);
        }
    }

    @Override
    public void destroy() {
        System.out.println("当前节点下线");
        for(Map.Entry<String,CloseableClient> entry:leaseKeepAliveClientMap.entrySet()) {
            entry.getValue().close();
            try {
                kvClient.delete(ByteSequence.from(entry.getKey(), StandardCharsets.UTF_8)).get();
            } catch (InterruptedException | ExecutionException e) {
                throw new RuntimeException(e);
            }
        }
        if(kvClient != null) {
            kvClient.close();
        }
        if(client != null) {
            client.close();
        }
        if(leaseClient != null) {
            leaseClient.close();
        }
        if(watchClient != null) {
            watchClient.close();
        }
        System.out.println("当前节点下线成功");
    }
    @Override
    public void heartBeat() {
    }
//    @Override
//    public void watch(String serviceKey) {
//        System.out.println("开启watch监控,serviceKey: "+serviceKey);
//        watchClient = client.getWatchClient();
//        boolean isNewWatch = watchingKeys.add(serviceKey);
//        if (isNewWatch) {
//            watchClient.watch(ByteSequence.from(serviceKey, StandardCharsets.UTF_8), response -> {
//                for (WatchEvent event : response.getEvents()) {
//                    // 【核心变化】遍历所有观察者，根据事件类型通知
//                    for (RegistryChangeListener listener : listeners) {
//                        switch (event.getEventType()) {
//                            case PUT:
//                                listener.onUpdate(serviceKey);
//                                break;
//                            case DELETE:
//                                listener.onDelete(serviceKey);
//                                break;
//                            default:
//                                break;
//                        }
//                    }
//                }
//            });
//        }
//    }
    @Override
    public void watch(String serviceKey) {
        // serviceKey 此时传入的是 searchPrefix，即 "/rpc/UserService:1.0/"

        Watch watchClient = client.getWatchClient();
        boolean isNewWatch = watchingKeys.add(serviceKey);

        if (isNewWatch) {
            System.out.println("开启前缀watch监控, serviceKey: " + serviceKey);
            // 【关键修复】必须增加 WatchOption 并设置为 isPrefix(true)
            WatchOption watchOption = WatchOption.builder().isPrefix(true).build();

            // 传入 option
            watchClient.watch(ByteSequence.from(serviceKey, StandardCharsets.UTF_8), watchOption, response -> {
                for (WatchEvent event : response.getEvents()) {
                    for (RegistryChangeListener listener : listeners) {
                        switch (event.getEventType()) {
                            case PUT:
                            case DELETE:
                                // 只要该前缀下有任何子节点变动，通知观察者清理缓存
                                listener.onUpdate(serviceKey);
                                break;
                            default:
                                break;
                        }
                    }
                }
            });
        }
    }
}