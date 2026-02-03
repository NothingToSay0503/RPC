package com.cong.rpc.core.registry;

import com.cong.rpc.core.model.ServiceMetaInfo;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

public class RegistryServiceCache {
    private RegistryServiceCache() {}
    /**
     * 2. 静态内部类实现单例
     */
    private static class SingletonHolder {
        private static final RegistryServiceCache INSTANCE = new RegistryServiceCache();
    }
    /**
     * 3. 对外暴露获取实例的方法
     */
    public static RegistryServiceCache getInstance() {
        return SingletonHolder.INSTANCE;
    }

    private final Map<String, List<ServiceMetaInfo>> serviceCache = new ConcurrentHashMap<>();

    /**
     * 写缓存（刷新逻辑）
     *
     * @param serviceKey 服务键
     * @param newServiceList 新的节点列表
     */
    public void writeCache(String serviceKey, List<ServiceMetaInfo> newServiceList) {
        if (serviceKey == null || newServiceList == null) {
            return;
        }
        // 直接替换整个服务的列表，实现刷新
        // 使用 CopyOnWriteArrayList 确保消费者在读取旧列表时，不会因写操作报错
        this.serviceCache.put(serviceKey, new CopyOnWriteArrayList<>(newServiceList));
    }
    /**
     * 读缓存
     *
     * @param serviceKey 服务键
     * @return 节点列表
     */
    public List<ServiceMetaInfo> readCache(String serviceKey) {
        List<ServiceMetaInfo> newServiceList = this.serviceCache.get(serviceKey);
        if (newServiceList == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(newServiceList);
    }
    /**
     * 清除某个服务的缓存
     */
    public void clearCache(String serviceKey) {
        serviceCache.remove(serviceKey);
    }
    /**
     * 清空所有缓存
     */
    public void clearAll() {
        this.serviceCache.clear();
    }
}
