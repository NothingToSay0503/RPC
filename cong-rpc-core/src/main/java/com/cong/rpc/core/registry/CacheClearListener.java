package com.cong.rpc.core.registry;

/**
 * 专门用于清理本地缓存的监听器
 */
public class CacheClearListener implements RegistryChangeListener {
    @Override
    public void onUpdate(String serviceKey) {
        System.out.println("观察者监听到更新事件，准备清理缓存: " + serviceKey);
        RegistryServiceCache.getInstance().clearCache(serviceKey);
    }

    @Override
    public void onDelete(String serviceKey) {
        System.out.println("观察者监听到删除事件，准备清理缓存: " + serviceKey);
        RegistryServiceCache.getInstance().clearCache(serviceKey);
    }
}
