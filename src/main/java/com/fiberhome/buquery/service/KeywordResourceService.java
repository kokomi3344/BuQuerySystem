package com.fiberhome.buquery.service;

import java.util.Map;
import java.util.List;

/**
 * 关键词资源服务接口
 * 负责提供关键词与资源的映射关系
 */
public interface KeywordResourceService {
    /**
     * 获取关键词资源映射关系
     * 返回格式：关键词类型 -> 资源列表（包含资源编码、名称等信息）
     * 
     * @return 关键词资源映射Map
     */
    Map<String, List<Map<String, String>>> getKeywordResourceMap();
}
