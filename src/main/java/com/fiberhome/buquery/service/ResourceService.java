package com.fiberhome.buquery.service;

import com.fiberhome.buquery.entity.ResourceEntity;
import com.fiberhome.buquery.entity.ResourceParamEntity;
import com.fiberhome.buquery.entity.ResourceBusinessEntity;
import com.fiberhome.buquery.common.Page;

import java.util.List;
import java.util.Map;

/**
 * 资源服务接口
 * 负责资源的管理，包括资源的增删改查、状态更新、参数管理和业务关联
 */
public interface ResourceService {
    /**
     * 创建资源
     * 
     * @param resource 资源实体
     * @return 新创建的资源ID
     */
    Integer createResource(ResourceEntity resource);
    
    /**
     * 根据ID获取资源详情
     * 
     * @param id 资源ID
     * @return 资源实体
     */
    ResourceEntity getResourceById(Integer id);
    
    /**
     * 根据资源编码获取资源详情
     * 
     * @param resourceCode 资源编码
     * @return 资源实体
     */
    ResourceEntity getResourceByCode(String resourceCode);
    
    /**
     * 根据资源编码获取资源详情（别名方法）
     * 
     * @param resourceCode 资源编码
     * @return 资源实体
     */
    ResourceEntity getByResourceCode(String resourceCode);
    
    /**
     * 获取所有资源列表
     * 
     * @return 所有资源列表
     */
    List<ResourceEntity> getAllResources();
    
    /**
     * 分页查询资源列表
     * 
     * @param page 分页对象
     * @param keyword 搜索关键词
     * @return 资源列表
     */
    List<ResourceEntity> getResourceList(Page page, String keyword);
    
    /**
     * 查询资源总数
     * 
     * @param keyword 搜索关键词
     * @return 资源总数
     */
    long getResourceCount(String keyword);
    
    /**
     * 根据业务ID获取关联的资源列表
     * 
     * @param businessId 业务ID
     * @return 资源业务关联实体列表
     */
    List<ResourceBusinessEntity> getResourcesByBusinessId(Integer businessId);
    
    /**
     * 更新资源信息
     * 
     * @param resource 资源实体
     */
    void updateResource(ResourceEntity resource);
    
    /**
     * 根据ID删除资源
     * 
     * @param id 资源ID
     */
    void deleteResource(Integer id);
    

    
    /**
     * 更新资源状态
     * 
     * @param resourceCode 资源编码
     * @param status 新状态
     */
    void updateResourceStatus(String resourceCode, Integer status);
    
    /**
     * 获取资源详情（包含参数等信息）
     * 
     * @param resourceCode 资源编码
     * @return 资源详情Map
     */
    Map<String, Object> getResourceDetail(String resourceCode);
    
    /**
     * 获取资源的参数列表
     * 
     * @param resourceCode 资源编码
     * @return 资源参数列表
     */
    List<ResourceParamEntity> getResourceParams(String resourceCode);
    
    /**
     * 添加资源参数
     * 
     * @param param 资源参数实体
     * @return 新创建的参数ID
     */
    Integer addResourceParam(ResourceParamEntity param);
    
    /**
     * 更新资源参数
     * 
     * @param param 资源参数实体
     */
    void updateResourceParam(ResourceParamEntity param);
    
    /**
     * 删除资源参数
     * 
     * @param id 参数ID
     */
    void deleteResourceParam(Integer id);
}
