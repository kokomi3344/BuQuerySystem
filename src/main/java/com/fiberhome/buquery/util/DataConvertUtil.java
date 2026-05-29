package com.fiberhome.buquery.util;

import java.lang.reflect.Method;

/**
 * 数据转换工具类
 * 提供IP地址转换、时间戳格式化、字典翻译等常用数据转换方法
 */
public class DataConvertUtil {

    /**
     * 将IP地址转换为数字格式
     * 
     * @param ip IP地址字符串，如"192.168.1.1"
     * @return 数字格式的IP地址，转换失败返回原值
     */
    public static String ipToLong(String ip) {
        if (ip == null || ip.isEmpty()) {
            return ip;
        }
        
        try {
            String[] parts = ip.split("\\.");
            if (parts.length != 4) {
                return ip;
            }
            
            long result = 0;
            for (int i = 0; i < 4; i++) {
                result = result * 256 + Long.parseLong(parts[i]);
            }
            return String.valueOf(result);
        } catch (Exception e) {
            return ip;
        }
    }

    /**
     * 将数字格式转换为IP地址
     * 
     * @param longIp 数字格式的IP地址
     * @return IP地址字符串，转换失败返回原值
     */
    public static String longToIp(String longIp) {
        if (longIp == null || longIp.isEmpty()) {
            return longIp;
        }
        
        try {
            long ipLong = Long.parseLong(longIp);
            StringBuilder sb = new StringBuilder();
            sb.append((ipLong >> 24) & 0xFF).append(".");
            sb.append((ipLong >> 16) & 0xFF).append(".");
            sb.append((ipLong >> 8) & 0xFF).append(".");
            sb.append(ipLong & 0xFF);
            return sb.toString();
        } catch (Exception e) {
            return longIp;
        }
    }

    /**
     * 格式化时间戳为日期时间字符串
     * 默认格式为yyyy-MM-dd HH:mm:ss
     * 
     * @param timestamp 时间戳（秒）
     * @return 格式化后的日期时间字符串
     */
    public static String formatTimestamp(String timestamp) {
        if (timestamp == null || timestamp.isEmpty()) {
            return timestamp;
        }
        
        try {
            long time = Long.parseLong(timestamp);
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            java.util.Date date = new java.util.Date(time * 1000);
            return sdf.format(date);
        } catch (Exception e) {
            return timestamp;
        }
    }

    /**
     * 格式化时间戳为指定格式的日期时间字符串
     * 
     * @param timestamp 时间戳（秒）
     * @param pattern 日期格式，如"yyyy-MM-dd HH:mm:ss"
     * @return 格式化后的日期时间字符串
     */
    public static String formatTimestamp(String timestamp, String pattern) {
        if (timestamp == null || timestamp.isEmpty()) {
            return timestamp;
        }
        
        if (pattern == null || pattern.isEmpty()) {
            pattern = "yyyy-MM-dd HH:mm:ss";
        }
        
        try {
            long time = Long.parseLong(timestamp);
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(pattern);
            java.util.Date date = new java.util.Date(time * 1000);
            return sdf.format(date);
        } catch (Exception e) {
            return timestamp;
        }
    }

    /**
     * 格式化时间戳为日期字符串（yyyy-MM-dd）
     * 
     * @param timestamp 时间戳（秒）
     * @return 格式化后的日期字符串
     */
    public static String formatDate(String timestamp) {
        return formatTimestamp(timestamp, "yyyy-MM-dd");
    }

    /**
     * 格式化时间戳为时间字符串（HH:mm:ss）
     * 
     * @param timestamp 时间戳（秒）
     * @return 格式化后的时间字符串
     */
    public static String formatTime(String timestamp) {
        return formatTimestamp(timestamp, "HH:mm:ss");
    }

    /**
     * 翻译字典编码为中文名称
     * 
     * @param dictType 字典类型
     * @param code 字典编码
     * @return 字典中文名称
     */
    public static String translateDict(String dictType, String code) {
        return DictCacheUtil.getDictName(dictType, code);
    }

    /**
     * 翻译字典编码为中文名称（不指定类型）
     * 如果存在多条记录，返回创建时间最新的一条
     * 
     * @param code 字典编码
     * @return 字典中文名称
     */
    public static String translateDict(String code) {
        return DictCacheUtil.getDictNameByCode(code);
    }

    /**
     * 翻译任务状态编码为中文名称
     * 
     * @param status 状态编码
     * @return 状态中文名称
     */
    public static String translateStatus(String status) {
        if (status == null || status.isEmpty()) {
            return status;
        }
        
        switch (status) {
            case "pending":
                return "待执行";
            case "running":
                return "执行中";
            case "success":
            case "completed":
                return "已完成";
            case "failed":
                return "失败";
            case "stopped":
                return "已停止";
            default:
                return status;
        }
    }

    /**
     * 通过反射调用指定名称的转换方法（单参数）
     * 
     * @param methodName 方法名
     * @param value 参数值
     * @return 方法返回值，调用失败返回原值
     */
    public static String invokeMethod(String methodName, String value) {
        if (methodName == null || methodName.isEmpty() || value == null) {
            return value;
        }
        
        try {
            Method[] methods = DataConvertUtil.class.getDeclaredMethods();
            for (Method method : methods) {
                if (method.getName().equals(methodName)) {
                    Class<?>[] paramTypes = method.getParameterTypes();
                    if (paramTypes.length == 1 && paramTypes[0] == String.class) {
                        Object result = method.invoke(null, value);
                        return result != null ? result.toString() : value;
                    }
                }
            }
        } catch (Exception e) {
            return value;
        }
        
        return value;
    }

    /**
     * 通过反射调用指定名称的转换方法（双参数）
     * 
     * @param methodName 方法名
     * @param value 第一个参数值
     * @param param 第二个参数值
     * @return 方法返回值，调用失败返回原值
     */
    public static String invokeMethod(String methodName, String value, String param) {
        if (methodName == null || methodName.isEmpty() || value == null) {
            return value;
        }
        
        try {
            Method[] methods = DataConvertUtil.class.getDeclaredMethods();
            for (Method method : methods) {
                if (method.getName().equals(methodName)) {
                    Class<?>[] paramTypes = method.getParameterTypes();
                    if (paramTypes.length == 2 && paramTypes[0] == String.class && paramTypes[1] == String.class) {
                        Object result = method.invoke(null, value, param);
                        return result != null ? result.toString() : value;
                    }
                }
            }
        } catch (Exception e) {
            return value;
        }
        
        return invokeMethod(methodName, value);
    }
}
