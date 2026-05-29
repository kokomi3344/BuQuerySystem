package com.fiberhome.buquery.service;

import com.fiberhome.buquery.entity.BusinessEntity;

import java.util.List;

/**
 * 业务服务接口
 * 负责业务分类的层级管理和树形结构操作
 */
public interface BusinessService {
    /**
     * 获取一级业务分类列表
     * 
     * @return 一级业务分类列表
     */
    List<BusinessEntity> getFirstLevel();
    
    /**
     * 根据一级业务分类获取二级业务分类列表
     * 
     * @param businessFirst 一级业务分类名称
     * @return 二级业务分类列表
     */
    List<BusinessEntity> getSecondLevel(String businessFirst);
    
    /**
     * 根据一级和二级业务分类获取三级业务分类列表
     * 
     * @param businessFirst 一级业务分类名称
     * @param businessSecond 二级业务分类名称
     * @return 三级业务分类列表
     */
    List<BusinessEntity> getThirdLevel(String businessFirst, String businessSecond);
    
    /**
     * 根据业务ID获取业务分类详情
     * 
     * @param businessId 业务ID
     * @return 业务分类实体
     */
    BusinessEntity getByBusinessId(Integer businessId);
    
    /**
     * 获取完整的业务分类树形结构
     * 
     * @return 业务分类树形列表
     */
    List<BusinessEntity> getBusinessTree();
    
    /**
     * 创建业务分类
     * 
     * @param entity 业务分类实体
     * @return 新创建的业务分类ID
     */
    Integer createBusiness(BusinessEntity entity);
    
    /**
     * 更新业务分类信息
     * 
     * @param entity 业务分类实体
     */
    void updateBusiness(BusinessEntity entity);
    
    /**
     * 删除业务分类
     * 
     * @param businessId 业务分类ID
     */
    void deleteBusiness(Integer businessId);
}
