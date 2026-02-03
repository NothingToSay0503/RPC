package com.cong.rpc.core.registry;

/**
 * 注册中心变更监听器接口
 */
public interface RegistryChangeListener {
    /**
     * 当节点新增或更新时触发
     * @param serviceKey 服务键
     */
    void onUpdate(String serviceKey);

    /**
     * 当节点删除时触发
     * @param serviceKey 服务键
     */
    void onDelete(String serviceKey);
}
