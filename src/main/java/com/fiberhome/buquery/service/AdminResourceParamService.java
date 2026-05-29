package com.fiberhome.buquery.service;

import com.fiberhome.buquery.entity.ResourceParamEntity;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * 后台管理资源参数服务接口
 * 提供资源参数的增删改查功能
 */
public interface AdminResourceParamService {
    
    /**
     * 分页查询资源参数列表
     * 
     * @param resourceCode 资源编码
     * @param pageNo 页码
     * @param pageItems 每页数量
     * @return 包含 list 和 total 的 Map
     */
    Map<String, Object> getResourceParamList(String resourceCode, Integer pageNo, Integer pageItems);
    
    /**
     * 根据 ID 获取资源参数详情
     * 
     * @param id 参数 ID
     * @return 资源参数实体
     */
    ResourceParamEntity getResourceParamById(Integer id);
    
    /**
     * 创建资源参数
     * 
     * @param entity 资源参数实体
     */
    void createResourceParam(ResourceParamEntity entity);
    
    /**
     * 更新资源参数
     * 
     * @param entity 资源参数实体
     */
    void updateResourceParam(ResourceParamEntity entity);
    
    /**
     * 删除资源参数
     * 
     * @param id 参数 ID
     */
    void deleteResourceParam(Integer id);

    /**
     * 根据资源编码删除资源参数
     * @param resourceCode 资源编码
     */
    void deleteByResourceCode(String resourceCode);
}
