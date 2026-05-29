package com.fiberhome.buquery.service;

import com.fiberhome.buquery.entity.ResourceFieldMetadataEntity;

import java.util.List;

/**
 * 资源字段元数据服务接口
 * 负责资源字段元数据的管理，包括字段的增删改查和展示控制
 */
public interface ResourceFieldMetadataService {

    

    
    /**
     * 根据资源编码获取字段元数据列表
     * 
     * @param resourceCode 资源编码
     * @return 字段元数据列表
     */
    List<ResourceFieldMetadataEntity> getMetadataByResourceCode(String resourceCode);
    

    
    /**
     * 根据资源编码获取需要展示的字段元数据列表
     * 
     * @param resourceCode 资源编码
     * @return 需要展示的字段元数据列表
     */
    List<ResourceFieldMetadataEntity> getDisplayMetadataByResourceCode(String resourceCode);
    

    
    /**
     * 更新字段元数据
     * 
     * @param metadata 字段元数据实体
     */
    void updateMetadata(ResourceFieldMetadataEntity metadata);
    

    

    

    
    /**
     * 根据资源编码删除所有字段元数据
     * 
     * @param resourceCode 资源编码
     */
    void deleteMetadataByResourceCode(String resourceCode);
    
    /**
     * 创建字段元数据（别名方法）
     * 
     * @param metadata 字段元数据实体
     * @return 新创建的元数据ID
     */
    Integer create(ResourceFieldMetadataEntity metadata);
}
