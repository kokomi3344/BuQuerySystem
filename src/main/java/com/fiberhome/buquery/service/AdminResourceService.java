package com.fiberhome.buquery.service;

import com.fiberhome.buquery.entity.ResourceEntity;

import java.util.List;
import java.util.Map;

/**
 * 后台管理资源服务接口
 * 提供资源的增删改查、状态管理和测试等功能
 */
public interface AdminResourceService {
    
    /**
     * 分页查询资源列表
     * 
     * @param keyword 搜索关键词
     * @param pageNo 页码
     * @param pageItems 每页数量
     * @return 包含 list 和 total 的 Map
     */
    Map<String, Object> getResourceList(String keyword, Integer pageNo, Integer pageItems);
    
    /**
     * 根据编码获取资源详情
     * 
     * @param resourceCode 资源编码
     * @return 资源实体
     */
    ResourceEntity getResourceByCode(String resourceCode);
    
    /**
     * 创建资源
     * 
     * @param entity 资源实体
     */
    void createResource(ResourceEntity entity);
    
    /**
     * 更新资源
     * 
     * @param entity 资源实体
     */
    void updateResource(ResourceEntity entity);
    
    /**
     * 删除资源
     * 
     * @param resourceCode 资源编码
     * @param id 资源 ID
     */
    void deleteResource(String resourceCode, Integer id);
    
    /**
     * 更新资源状态
     * 
     * @param resourceCode 资源编码
     * @param status 状态
     */
    void updateResourceStatus(String resourceCode, Integer status);
    
    /**
     * 校验资源信息是否重复
     * 
     * @param resourceCode 资源编码
     * @param apiUrl 接口地址
     * @param resourceName 资源名称
     * @param resultTable 结果表名
     * @param excludeResourceCode 排除的资源编码（编辑时传入）
     * @return 校验结果，包含 isDuplicate 和 duplicateFields
     */
    Map<String, Object> checkResourceDuplicate(String resourceCode, String apiUrl, String resourceName, String resultTable, String excludeResourceCode);
    
    /**
     * 测试接口并获取元数据
     * 
     * @param resourceCode 资源编码
     * @param apiUrl 接口地址
     * @param apiMethod 请求方法
     * @param needToken 是否需要 Token
     * @param tokenUrl Token 获取地址
     * @param paramList 参数列表，包含 queryType、apiQueryType 等
     * @return 包含 metadata 列表的 Map
     */
    Map<String, Object> testResourceAndFetchMetadata(String resourceCode, String apiUrl, String apiMethod, Integer needToken, String tokenUrl, List<Map<String, Object>> paramList);
}
