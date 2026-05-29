package com.fiberhome.buquery.util;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;

/**
 * 字典缓存工具类
 * 从数据库加载字典数据到内存缓存，提供快速的字典翻译功能
 */
@Component
public class DictCacheUtil {

    private static final Logger logger = LoggerFactory.getLogger(DictCacheUtil.class);

    /** Spring JDBC模板 */
    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** 静态实例引用，用于静态方法访问Spring Bean */
    private static DictCacheUtil instance;

    /** 字典缓存，结构为：type -> (code -> name) */
    private static Map<String, Map<String, String>> dictCache = new HashMap<>();

    /** 按编码索引的字典缓存，结构为：code -> name（多条时取最新） */
    private static Map<String, String> codeCache = new HashMap<>();

    /**
     * 初始化方法，在Spring容器启动时自动执行
     * 加载所有字典数据到缓存
     */
    @PostConstruct
    public void init() {
        instance = this;
        loadAllDict();
    }

    /**
     * 从数据库加载所有字典数据到缓存
     * 查询dictionary表中所有未删除的字典记录
     */
    private void loadAllDict() {
        try {
            String sql = "SELECT type, code, name, create_time FROM dictionary WHERE delete_flag = 0 ORDER BY create_time DESC";
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql);
            
            dictCache.clear();
            codeCache.clear();
            
            for (Map<String, Object> row : list) {
                String type = (String) row.get("type");
                String code = (String) row.get("code");
                String name = (String) row.get("name");
                
                if (!dictCache.containsKey(type)) {
                    dictCache.put(type, new HashMap<>());
                }
                dictCache.get(type).put(code, name);
                
                if (!codeCache.containsKey(code)) {
                    codeCache.put(code, name);
                }
            }
            
            logger.info("字典缓存加载完成，共 {} 种类型，{} 个编码", dictCache.size(), codeCache.size());
        } catch (Exception e) {
            logger.error("加载字典缓存失败", e);
        }
    }

    /**
     * 根据字典类型和编码获取中文名称
     * 
     * @param dictType 字典类型
     * @param code 字典编码
     * @return 字典中文名称，未找到返回原编码
     */
    public static String getDictName(String dictType, String code) {
        if (dictType == null || code == null) {
            return code;
        }
        
        Map<String, String> typeMap = dictCache.get(dictType);
        if (typeMap == null) {
            return code;
        }
        
        String name = typeMap.get(code);
        return name != null ? name : code;
    }

    public static void refreshCache() {
        if (instance != null) {
            instance.loadAllDict();
        }
    }

    public static Map<String, String> getDictByType(String dictType) {
        if (dictType == null) {
            return new HashMap<>();
        }
        Map<String, String> typeMap = dictCache.get(dictType);
        return typeMap != null ? typeMap : new HashMap<>();
    }

    /**
     * 根据字典编码获取中文名称（不指定类型）
     * 如果存在多条记录，返回创建时间最新的一条
     * 
     * @param code 字典编码
     * @return 字典中文名称，未找到返回原编码
     */
    public static String getDictNameByCode(String code) {
        if (code == null) {
            return code;
        }
        
        String name = codeCache.get(code);
        return name != null ? name : code;
    }
}