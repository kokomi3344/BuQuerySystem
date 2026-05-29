package com.fiberhome.buquery.service.impl;

import com.fiberhome.buquery.dao.ResourceFieldMetadataDao;
import com.fiberhome.buquery.entity.ResourceFieldMetadataEntity;
import com.fiberhome.buquery.service.ResourceFieldMetadataService;
import com.fiberhome.buquery.common.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.List;

/**
 * 资源字段元数据服务实现类
 * 实现资源字段元数据的管理操作，包含异常处理和日志记录
 */
@Service
public class ResourceFieldMetadataServiceImpl implements ResourceFieldMetadataService {

    private static final Logger logger = LoggerFactory.getLogger(ResourceFieldMetadataServiceImpl.class);

    /** 资源字段元数据访问对象 */
    @Autowired
    private ResourceFieldMetadataDao resourceFieldMetadataDao;





    @Override
    public List<ResourceFieldMetadataEntity> getMetadataByResourceCode(String resourceCode) {
        try {
            return resourceFieldMetadataDao.getByResourceCode(resourceCode);
        } catch (SQLException e) {
            logger.error("获取字段元数据列表失败", e);
            throw new BusinessException("获取字段元数据列表失败");
        }
    }

    @Override
    public List<ResourceFieldMetadataEntity> getDisplayMetadataByResourceCode(String resourceCode) {
        try {
            return resourceFieldMetadataDao.getDisplayByResourceCode(resourceCode);
        } catch (SQLException e) {
            logger.error("获取展示字段元数据列表失败", e);
            throw new BusinessException("获取展示字段元数据列表失败");
        }
    }



    @Override
    public void updateMetadata(ResourceFieldMetadataEntity metadata) {
        try {
            resourceFieldMetadataDao.update(metadata);
        } catch (SQLException e) {
            logger.error("更新字段元数据失败", e);
            throw new BusinessException("更新字段元数据失败");
        }
    }



    @Override
    public void deleteMetadataByResourceCode(String resourceCode) {
        try {
            resourceFieldMetadataDao.deleteByResourceCode(resourceCode);
        } catch (SQLException e) {
            logger.error("删除资源字段元数据失败", e);
            throw new BusinessException("删除资源字段元数据失败");
        }
    }







    @Override
    public Integer create(ResourceFieldMetadataEntity metadata) {
        try {
            return resourceFieldMetadataDao.create(metadata);
        } catch (SQLException e) {
            logger.error("创建字段元数据失败", e);
            throw new BusinessException("创建字段元数据失败");
        }
    }
}
