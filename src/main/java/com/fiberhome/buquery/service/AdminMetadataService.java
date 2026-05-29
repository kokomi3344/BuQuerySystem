package com.fiberhome.buquery.service;

import com.fiberhome.buquery.entity.ResourceFieldMetadataEntity;

import java.util.List;
import java.util.Map;

/**
 * 后台管理字段元数据服务接口
 * 提供字段元数据的增删改查功能
 */
public interface AdminMetadataService {
    
    /**
     * 分页查询资源字段元数据列表
     * 
     * @param resourceCode 资源编码
     * @param pageNo 页码
     * @param pageItems 每页数量
     * @return 包含 list 和 total 的 Map
     */
    Map<String, Object> getMetadataList(String resourceCode, Integer pageNo, Integer pageItems);
    
    /**
     * 根据 ID 获取元数据详情
     * 
     * @param id 元数据 ID
     * @return 字段元数据实体
     */
    ResourceFieldMetadataEntity getMetadataById(Integer id);
    
    /**
     * 创建字段元数据
     * 
     * @param entity 字段元数据实体
     */
    void createMetadata(ResourceFieldMetadataEntity entity);
    
    /**
     * 更新字段元数据
     * 
     * @param entity 字段元数据实体
     */
    void updateMetadata(ResourceFieldMetadataEntity entity);
    
    /**
     * 删除字段元数据
     * 
     * @param id 元数据 ID
     */
    void deleteMetadata(Integer id);
    
    /**
     * 根据字段中文名删除元数据
     * 
     * @param fieldNameCn 字段中文名
     */
    void deleteMetadataByFieldNameCn(String fieldNameCn);
    
    /**
     * 批量保存字段元数据
     * 
     * @param resourceCode 资源编码
     * @param resultTable 结果表名
     * @param metadataList 元数据列表
     */
    void batchSaveMetadata(String resourceCode, String resultTable, List<Map<String, Object>> metadataList);
}
