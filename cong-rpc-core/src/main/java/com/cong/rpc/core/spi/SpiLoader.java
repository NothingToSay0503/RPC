package com.cong.rpc.core.spi;

import cn.hutool.core.io.resource.ResourceUtil;
import com.cong.rpc.core.serializer.Serializer;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
//
//@Slf4j
//public class SpiLoader {
//    //存储已经加载好的类
//    private static Map<String, Map<String,Class<?>>> loaderMap=new ConcurrentHashMap<>();
//
//    //缓存已经加载的对象实例 实现单例模式
//    private static Map<String,Object> instanceCache=new ConcurrentHashMap<>();
//
//    //系统SPI目录
//    private static final String RPC_SYSTEM_SPI_DIR="META-INF/rpc/system/";
//
//    //用户自定义SPI目录
//    private static final String RPC_CUSTOM_SPI_DIR="META-INF/rpc/custom/";
//
//    private static final String[] SCAN_DIRS=new String[]{RPC_SYSTEM_SPI_DIR, RPC_CUSTOM_SPI_DIR};
//
//    //动态加载的类列表
//    private static final List<Class<?>> LOAD_CLASS_LIST= Arrays.asList(Serializer.class);
//
//    //
//    public static void loadAll(){
//        log.info("加载所有SPI");
//        for(Class<?> aClass: LOAD_CLASS_LIST){
//            load(aClass);
//        }
//    }
//    //获取某个接口的某个实例 比如key=json 就放回json序列器实现类
//    public static <T> T getInstance(Class<?> tClass,String key){
//        String tClassName=tClass.getName();
//        Map<String,Class<?>> classMap=loaderMap.get(tClassName);
//        if(classMap==null){
//            throw new RuntimeException(String.format("SPILoader未加载%s类型",tClassName));
//        }
//        if(!classMap.containsKey(key)){
//            throw new RuntimeException(String.format("SpiLoader的%s不存在key=%s的类型",tClassName,key));
//        }
//        Class<?> impClass=classMap.get(key);
//        String impClassName=impClass.getName();
//        if(!instanceCache.containsKey(impClassName)) {
//            try {
//                instanceCache.put(impClassName, impClass.newInstance());
//            } catch (InstantiationException | IllegalAccessException e) {
//                String errorMsg=String.format("%s类实例化失败",impClassName);
//                throw new RuntimeException(errorMsg,e);
//            }
//        }
//        return (T)instanceCache.get(impClassName);
//    }
//
//    //加载某个类的全部SPI实现，比如加载Serializer这个类的所有实现，有json,jdk,kyro等。
//    public static Map<String,Class<?>> load(Class<?> loadClass) {
//        log.info("加载类型为{}的SPI",loadClass.getName());
//        //扫描路径 用户优先级大于系统
//        Map<String,Class<?>> keyMap=new HashMap<>();
//        for(String dir: SCAN_DIRS){
//            String re=dir+loadClass.getName();
//            List<URL> resouces= ResourceUtil.getResources(dir+loadClass.getName());
//            for(URL url: resouces){
//                try{
//                    InputStreamReader inputStreamReader=new InputStreamReader(url.openStream());
//                    BufferedReader bufferedReader=new BufferedReader(inputStreamReader);
//                    String line;
//                    while((line=bufferedReader.readLine())!=null){
//                        String[] strArray=line.split("=");
//                        if(strArray.length>1){
//                            String key=strArray[0];
//                            String className=strArray[1];
//                            keyMap.put(key,Class.forName(className));
//                        }
//                    }
//
//                } catch (Exception e) {
//                    log.error("spi resouce load fail",e);
//                }
//            }
//        }
//        loaderMap.put(loadClass.getName(),keyMap);
//        return keyMap;
//    }
//}


//懒汉式，实例化类只有真正被get的时候才会初始化，而不是在load中扫描就通过Class.forName(className)初始化加载到JVM了

@Slf4j
public class SpiLoader {
    //存储已经加载好的类
    private static Map<String, Map<String,String>> loaderMap=new ConcurrentHashMap<>();

    //缓存已经加载的对象实例 实现单例模式
    private static Map<String,Object> instanceCache=new ConcurrentHashMap<>();

    //系统SPI目录
    private static final String RPC_SYSTEM_SPI_DIR="META-INF/rpc/system/";

    //用户自定义SPI目录
    private static final String RPC_CUSTOM_SPI_DIR="META-INF/rpc/custom/";

    private static final String[] SCAN_DIRS=new String[]{RPC_SYSTEM_SPI_DIR, RPC_CUSTOM_SPI_DIR};

    //动态加载的类列表
    private static final List<Class<?>> LOAD_CLASS_LIST= Arrays.asList(Serializer.class);

    //
    public static void loadAll(){
        log.info("加载所有SPI");
        for(Class<?> aClass: LOAD_CLASS_LIST){
            load(aClass);
        }
    }
    //获取某个接口的某个实例 比如key=json 就放回json序列器实现类
    public static <T> T getInstance(Class<?> tClass,String key){
        String tClassName=tClass.getName();
        Map<String,String> classMap=loaderMap.get(tClassName);
        if(classMap==null){
            synchronized (SpiLoader.class){
                classMap=loaderMap.get(tClassName);
                if(classMap==null){
                    classMap=load(tClass);
                }
            }
//            throw new RuntimeException(String.format("SPILoader未加载%s类型",tClassName));
        }
        if(!classMap.containsKey(key)){
            throw new RuntimeException(String.format("SpiLoader的%s不存在key=%s的类型",tClassName,key));
        }
        String impClassName=classMap.get(key);
        if(impClassName==null){
            throw new RuntimeException("未找到对应的实现类类型");
        }
//        if(!instanceCache.containsKey(impClassName)) {
//            synchronized (instanceCache) {
//                if(!instanceCache.containsKey(impClassName)) {
//                    try {
//                        instanceCache.put(impClassName, Class.forName(impClassName).getConstructor().newInstance());
//                    } catch (ClassNotFoundException |NoSuchMethodException|IllegalAccessException|InstantiationException| InvocationTargetException e) {
//                        String errorMsg=String.format("%s类实例化失败",impClassName);
//                        throw new RuntimeException(errorMsg,e);
//                    }
//                }
//            }
//        }
//        return (T)instanceCache.get(impClassName);
        Object instance = instanceCache.computeIfAbsent(impClassName, name -> {
            try {
                return Class.forName(name).getConstructor().newInstance();
            } catch (Exception e) {
                throw new RuntimeException(name + " 实例化失败", e);
            }
        });
        return (T)instance;
    }

    //加载某个类的全部SPI实现，比如加载Serializer这个类的所有实现，有json,jdk,kyro等。
    private static Map<String,String> load(Class<?> loadClass) {
        log.info("加载类型为{}的SPI",loadClass.getName());
        //扫描路径 用户优先级大于系统
        Map<String,String> keyMap=new HashMap<>();
        for(String dir: SCAN_DIRS){
            String re=dir+loadClass.getName();
            List<URL> resouces= ResourceUtil.getResources(dir+loadClass.getName());
            for(URL url: resouces){
                try{
                    InputStreamReader inputStreamReader=new InputStreamReader(url.openStream());
                    BufferedReader bufferedReader=new BufferedReader(inputStreamReader);
                    String line;
                    while((line=bufferedReader.readLine())!=null){
                        String[] strArray=line.split("=");
                        if(strArray.length>1){
                            String key=strArray[0];
                            String className=strArray[1];
                            keyMap.put(key,className);
                        }
                    }

                } catch (Exception e) {
                    log.error("spi resouce load fail",e);
                }
            }
        }
        loaderMap.put(loadClass.getName(),keyMap);
        return keyMap;
    }
}