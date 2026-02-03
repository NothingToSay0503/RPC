package com.cong.rpc.core.untils;
//package com.cong.rpc.core.untils;
//
//import cn.hutool.core.util.StrUtil;
//import cn.hutool.setting.dialect.Props;
//
///**
// * 配置工具类
// */
//public class ConfigUtils {
//
//    /**
//     * 加载配置对象
//     *
//     * @param tClass
//     * @param prefix
//     * @param <T>
//     * @return
//     */
//    //环境，比如application-dev.properties 调用的时候environment就传入dev
//    public static <T> T loadConfig(Class<T> tClass, String prefix) {
//        return loadConfig(tClass, prefix, "");
//    }
//
//    /**
//     * 加载配置对象，支持区分环境
//     *
//     * @param tClass
//     * @param prefix
//     * @param environment
//     * @param <T>
//     * @return
//     */
//    //构建配置文件名字传入，利用hutool工具包返回配置类对象
//    public static <T> T loadConfig(Class<T> tClass, String prefix, String environment,String fileType) {
//        StringBuilder configFileBuilder = new StringBuilder("application");
//        if (StrUtil.isNotBlank(environment)) {
//            configFileBuilder.append("-").append(environment);
//        }
//        configFileBuilder.append(".properties");
//        Props props = new Props(configFileBuilder.toString());
//        return props.toBean(tClass, prefix);
//    }
//}


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.io.watch.WatchMonitor;
import cn.hutool.core.io.watch.WatchUtil;
import cn.hutool.core.io.watch.Watcher;
import cn.hutool.core.util.StrUtil;
import cn.hutool.setting.dialect.Props;
import cn.hutool.setting.yaml.YamlUtil;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.WatchEvent;
import java.util.Map;

public class ConfigUtils {

    public static <T> T loadConfig(Class<T> tClass, String prefix) {
        return loadConfig(tClass, prefix, "");
    }

    /**
     * 加载配置对象，支持 properties 和 yml
     */
    public static <T> T loadConfig(Class<T> tClass, String prefix, String environment) {
        StringBuilder configFileBuilder = new StringBuilder("application");
        if (StrUtil.isNotBlank(environment)) {
            configFileBuilder.append("-").append(environment);
        }

        String baseName = configFileBuilder.toString();
        // 优先级：先找 yml，再找 yaml，最后找 properties (可根据喜好调整顺序)
        String[] extensions = {".properties",".yml", ".yaml"};

        for (String ext : extensions) {
            String fileName = baseName + ext;
            // 检查资源文件是否存在
            if (ResourceUtil.getResource(fileName) != null) {
                return loadConfigByFile(tClass, prefix, fileName);
            }
        }
        return null;
    }

    /**
     * 根据文件后缀名选择加载方式
     */
    private static <T> T loadConfigByFile(Class<T> tClass, String prefix, String fileName) {
        if (fileName.endsWith(".properties")) {
            Props props = new Props(fileName);
            return props.toBean(tClass, prefix);
        } else if (fileName.endsWith(".yml") || fileName.endsWith(".yaml")) {
            // 加载 YAML 文件为 Map
            Map<String, Object> yamlMap = YamlUtil.loadByPath(fileName);
            // 如果有前缀，获取前缀下的内容
            if (StrUtil.isNotBlank(prefix)) {
                Object prefixConfig = yamlMap.get(prefix);
                if (prefixConfig instanceof Map) {
                    return BeanUtil.toBean(prefixConfig, tClass);
                }
            }
            System.out.println("加载配置文件:"+yamlMap.toString());
            return BeanUtil.toBean(yamlMap, tClass);
        }
        return null;
    }
    public static void watchConfig(Object targetObj, String prefix, String environment) {
        String fileName = "application" + (environment.isEmpty() ? "" : "-" + environment) + ".properties";
        File configFile = FileUtil.file(ResourceUtil.getResource(fileName));
        WatchMonitor watchMonitor = WatchUtil.create(configFile, WatchMonitor.ENTRY_MODIFY);
        watchMonitor.setWatcher(new Watcher() {
            @Override
            public void onModify(WatchEvent<?> event, Path currentPath) {
                System.out.println("检测到配置文件发生修改"+event.context());
                //重新加载Props
                Props newProps = new Props(fileName);
                BeanUtil.copyProperties(newProps.toBean(targetObj.getClass(), prefix), targetObj);
                System.out.println("配置对象已自动更新: " + targetObj);
            }

            @Override
            public void onCreate(WatchEvent<?> event, Path currentPath) {

            }

            @Override
            public void onDelete(WatchEvent<?> event, Path currentPath) {

            }

            @Override
            public void onOverflow(WatchEvent<?> event, Path currentPath) {

            }
        });
        watchMonitor.start();
        System.out.println("开始监听");
    }
}
