package com.fiberhome.buquery.service;

import com.fiberhome.buquery.entity.ResourceBusinessEntity;

import java.util.List;
import java.util.Map;

/**
 * 后台管理资源业务关系服务接口
 * 提供资源业务关系的增删改查功能
 */
public interface AdminResourceBusinessService {
    
    /**
     * 分页查询资源列表（用于资源业务关系弹窗）
     * 查询所有非删除、非禁用状态的资源，包含查询参数信息
     * 
     * @param keyword 搜索关键词
     * @param queryType 查询类型
     * @param businessIds 业务 ID 列表（可选，逗号分隔）
     * @param pageNo 页码
     * @param pageItems 每页数量
     * @return 包含 list 和 total 的 Map，list 中包含 resourceCode、resourceName、apiUrl、resultTable、queryTypes、isLinked
     */
    Map<String, Object> getResourceBusinessResourceList(String keyword, String queryType, String businessIds, Integer pageNo, Integer pageItems);
    
    /**
     * 获取资源业务关系列表
     * 
     * @param resourceCode 资源编码（可选）
     * @param businessIds 业务 ID 列表（可选，逗号分隔）
     * @param pageNo 页码
     * @param pageItems 每页数量
     * @return 包含 list 和 total 的 Map
     */
    Map<String, Object> getResourceBusinessList(String resourceCode, String businessIds, Integer pageNo, Integer pageItems);
    
    /**
     * 根据 ID 获取资源业务关系详情
     * 
     * @param id 关系 ID
     * @return 资源业务关系实体
     */
    ResourceBusinessEntity getResourceBusinessById(Integer id);
    
    /**
     * 创建资源业务关系
     * 
     * @param resourceCode 资源编码
     * @param businessIds 业务 ID 列表
     */
    void createResourceBusiness(String resourceCode, List<Integer> businessIds);
    
    /**
     * 批量创建资源业务关系（支持多个资源）
     * 
     * @param resourceCodes 资源编码列表
     * @param businessIds 业务 ID 列表
     */
    void createResourceBusinessBatch(List<String> resourceCodes, List<Integer> businessIds);
    
    /**
     * 从匹配后的 pairs 创建资源业务关系
     * 
     * @param pairs 匹配后的资源-业务对列表，每个 pair 包含 resourceCode 和 businessId
     */
    void createResourceBusinessFromPairs(List<Map<String, Object>> pairs);
    
    /**
     * 更新资源业务关系
     * 
     * @param id 关系 ID
     * @param resourceCode 资源编码
     * @param businessIds 业务 ID 列表
     */
    void updateResourceBusiness(Integer id, String resourceCode, List<Integer> businessIds);
    
    /**
     * 批量更新资源业务关系（支持多个资源）
     * 
     * @param id 关系 ID
     * @param resourceCodes 资源编码列表
     * @param businessIds 业务 ID 列表
     */
    void updateResourceBusinessBatch(Integer id, List<String> resourceCodes, List<Integer> businessIds);
    
    /**
     * 删除资源业务关系
     * 
     * @param id 关系 ID
     */
    void deleteResourceBusiness(Integer id);
    /**
     * 逻辑删除资源业务关联（根据业务ID)
     *
     * @param businessId 业务ID
     */
    void deleteByBusinessId(Integer businessId);
    /**
     * 逻辑删除资源的所有业务关联
     *
     * @param resourceCode 资源编码
     */
    void deleteByResourceCode(String resourceCode);
}
