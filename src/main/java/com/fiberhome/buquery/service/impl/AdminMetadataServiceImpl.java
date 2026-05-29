package com.fiberhome.buquery.service.impl;

import com.fiberhome.buquery.common.BusinessException;
import com.fiberhome.buquery.common.Page;
import com.fiberhome.buquery.dao.ResourceFieldMetadataDao;
import com.fiberhome.buquery.entity.ResourceFieldMetadataEntity;
import com.fiberhome.buquery.service.AdminMetadataService;
import com.fiberhome.buquery.service.ResourceFieldMetadataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台管理字段元数据服务实现类
 * 提供字段元数据的增删改查功能
 */
@Service
public class AdminMetadataServiceImpl implements AdminMetadataService {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminMetadataServiceImpl.class);
    
    @Autowired
    private ResourceFieldMetadataDao resourceFieldMetadataDao;
    
    @Autowired
    private ResourceFieldMetadataService resourceFieldMetadataService;
    
    @Override
    public Map<String, Object> getMetadataList(String resourceCode, Integer pageNo, Integer pageItems) {
        try {
            Page page = new Page();
            page.setPageNo(pageNo != null ? pageNo : 1);
            page.setPageItems(pageItems != null ? pageItems : 10);
            
            List<ResourceFieldMetadataEntity> list = resourceFieldMetadataDao.getList(page, resourceCode);
            long total = resourceFieldMetadataDao.getCount(resourceCode);
            page.setTotalRows(total);
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", list);
            result.put("total", total);
            
            return result;
        } catch (SQLException e) {
            logger.error("获取字段元数据列表失败", e);
            throw new BusinessException("获取字段元数据列表失败");
        }
    }
    
    @Override
    public ResourceFieldMetadataEntity getMetadataById(Integer id) {
        try {
            return resourceFieldMetadataDao.getById(id);
        } catch (SQLException e) {
            logger.error("获取字段元数据详情失败", e);
            throw new BusinessException("获取字段元数据详情失败");
        }
    }
    
    @Override
    @Transactional
    public void createMetadata(ResourceFieldMetadataEntity entity) {
        try {
            entity.setCreateUser("-1");
            entity.setCreateTime(System.currentTimeMillis()/1000);
            resourceFieldMetadataDao.create(entity);
        } catch (SQLException e) {
            logger.error("创建字段元数据失败", e);
            throw new BusinessException("创建字段元数据失败");
        }
    }
    
    @Override
    @Transactional
    public void updateMetadata(ResourceFieldMetadataEntity entity) {
        try {
            resourceFieldMetadataDao.update(entity);
        } catch (SQLException e) {
            logger.error("更新字段元数据失败", e);
            throw new BusinessException("更新字段元数据失败");
        }
    }
    
    @Override
    @Transactional
    public void deleteMetadata(Integer id) {
        try {
            resourceFieldMetadataDao.delete(id);
        } catch (SQLException e) {
            logger.error("删除字段元数据失败", e);
            throw new BusinessException("删除字段元数据失败");
        }
    }
    
    @Override
    @Transactional
    public void deleteMetadataByFieldNameCn(String fieldNameCn) {
        try {
            resourceFieldMetadataDao.deleteByFieldNameCn(fieldNameCn);
        } catch (SQLException e) {
            logger.error("删除字段元数据失败", e);
            throw new BusinessException("删除字段元数据失败");
        }
    }
    
    @Override
    @Transactional
    public void batchSaveMetadata(String resourceCode, String resultTable, List<Map<String, Object>> metadataList) {
        try {
            resourceFieldMetadataDao.deleteByResourceCode(resourceCode);
            
            List<ResourceFieldMetadataEntity> entities = new java.util.ArrayList<>();
            for (Map<String, Object> metadata : metadataList) {
                ResourceFieldMetadataEntity entity = new ResourceFieldMetadataEntity();
                entity.setResourceCode(resourceCode);
                entity.setFieldNameEn((String) metadata.get("fieldNameEn"));
                entity.setFieldNameCn((String) metadata.get("fieldNameCn"));
                entity.setShowFieldName((String) metadata.get("showFieldName"));
                entity.setShowFieldEn((String) metadata.get("showFieldEn"));
                entity.setFieldType((String) metadata.get("fieldType"));
                entity.setFieldFormat((String) metadata.get("fieldFormat"));
                entity.setFieldFormatFunction((String) metadata.get("fieldFormatFunction"));
                entity.setIsDisplay((Integer) metadata.get("isDisplay"));
                entity.setDisplayOrder((Integer) metadata.get("displayOrder"));
                entity.setCreateUser("-1");
                entity.setCreateTime(System.currentTimeMillis() / 1000);
                entities.add(entity);
            }
            
            resourceFieldMetadataDao.batchUpsert(entities);
        } catch (SQLException e) {
            logger.error("批量保存字段元数据失败", e);
            throw new BusinessException("批量保存字段元数据失败");
        }
    }
}
