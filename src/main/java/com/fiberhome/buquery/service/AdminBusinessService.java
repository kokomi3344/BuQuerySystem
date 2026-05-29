package com.fiberhome.buquery.service;

import com.fiberhome.buquery.entity.BusinessEntity;

import java.util.List;
import java.util.Map;

/**
 * 后台管理业务服务接口
 * 提供业务分类的增删改查功能
 */
public interface AdminBusinessService {
    
    /**
     * 获取业务分类树
     * 
     * @return 业务分类树
     */
    List<BusinessEntity> getBusinessTree();
    
    /**
     * 获取三级业务分类列表
     * 
     * @param businessFirst 一级分类编码
     * @param businessSecond 二级分类编码
     * @return 三级业务分类列表
     */
    List<BusinessEntity> getThirdLevel(String businessFirst, String businessSecond);
    
    /**
     * 获取二级业务分类列表
     * 
     * @param businessFirst 一级分类编码，为空时返回所有去重后的二级分类
     * @return 二级业务分类列表
     */
    List<BusinessEntity> getSecondLevel(String businessFirst);
    
    /**
     * 获取业务分类列表（分页）
     * 
     * @param keyword 搜索关键词
     * @param pageNo 页码
     * @param pageItems 每页数量
     * @param businessFirst 一级分类编码
     * @param businessSecond 二级分类编码
     * @param businessThird 三级分类编码
     * @return 包含 list 和 total 的 Map
     */
    Map<String, Object> getBusinessList(String keyword, Integer pageNo, Integer pageItems,
                                        String businessFirst, String businessSecond, String businessThird);
    
    /**
     * 根据 ID 获取业务分类详情
     * 
     * @param businessId 业务 ID
     * @return 业务分类实体
     */
    BusinessEntity getBusinessById(Integer businessId);
    
    /**
     * 获取所有一级分类（去重）
     * 
     * @return 一级分类列表，包含 businessFirst 和 businessFirstName
     */
    List<Map<String, Object>> getUniqueFirstLevel();
    
    /**
     * 创建业务分类
     * 
     * @param entity 业务分类实体
     */
    void createBusiness(BusinessEntity entity);
    
    /**
     * 批量创建或更新业务分类
     * 
     * @param entities 业务分类实体列表
     */
    void createBusinessBatch(List<BusinessEntity> entities);
    
    /**
     * 更新业务分类
     * 
     * @param entity 业务分类实体
     */
    void updateBusiness(BusinessEntity entity);
    
    /**
     * 删除业务分类
     * 
     * @param businessId 业务 ID
     */
    void deleteBusiness(Integer businessId);
}
