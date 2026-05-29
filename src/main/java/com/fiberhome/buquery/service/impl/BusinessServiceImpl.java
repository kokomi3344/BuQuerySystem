package com.fiberhome.buquery.service.impl;

import com.fiberhome.buquery.common.BusinessException;
import com.fiberhome.buquery.dao.BusinessDao;
import com.fiberhome.buquery.entity.BusinessEntity;
import com.fiberhome.buquery.service.BusinessService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 业务服务实现类
 * 实现业务分类的层级管理和树形结构操作，包含异常处理和日志记录
 */
@Service
public class BusinessServiceImpl implements BusinessService {
    private static final Logger logger = LoggerFactory.getLogger(BusinessServiceImpl.class);

    /** 业务数据访问对象 */
    @Autowired
    private BusinessDao businessDao;

    /**
     * 获取一级业务分类列表
     * 
     * @return 一级业务分类列表
     */
    @Override
    public List<BusinessEntity> getFirstLevel() {
        try {
            return businessDao.findFirstLevel();
        } catch (Exception e) {
            logger.error("获取业务一级分类失败", e);
            throw new BusinessException("获取业务一级分类失败: " + e.getMessage());
        }
    }

    /**
     * 根据一级业务分类获取二级业务分类列表
     * 
     * @param businessFirst 一级业务分类名称
     * @return 二级业务分类列表
     */
    @Override
    public List<BusinessEntity> getSecondLevel(String businessFirst) {
        try {
            if (businessFirst == null || businessFirst.isEmpty()) {
                // 返回所有去重后的二级分类
                return businessDao.findAllDistinctSecondLevel();
            }
            return businessDao.findSecondLevel(businessFirst);
        } catch (Exception e) {
            logger.error("获取业务二级分类失败", e);
            throw new BusinessException("获取业务二级分类失败：" + e.getMessage());
        }
    }

    /**
     * 根据一级和二级业务分类获取三级业务分类列表
     * 
     * @param businessFirst 一级业务分类名称
     * @param businessSecond 二级业务分类名称
     * @return 三级业务分类列表
     */
    @Override
    public List<BusinessEntity> getThirdLevel(String businessFirst, String businessSecond) {
        try {
            return businessDao.findThirdLevel(businessFirst, businessSecond);
        } catch (Exception e) {
            logger.error("获取业务三级分类失败", e);
            throw new BusinessException("获取业务三级分类失败: " + e.getMessage());
        }
    }

    @Override
    public BusinessEntity getByBusinessId(Integer businessId) {
        try {
            return businessDao.findById(businessId);
        } catch (Exception e) {
            logger.error("根据 ID 获取业务失败", e);
            throw new BusinessException("根据 ID 获取业务失败：" + e.getMessage());
        }
    }

    @Override
    public List<BusinessEntity> getBusinessTree() {
        try {
            return businessDao.findFirstLevel();
        } catch (Exception e) {
            logger.error("获取业务分类树失败", e);
            throw new BusinessException("获取业务分类树失败: " + e.getMessage());
        }
    }

    @Override
    public Integer createBusiness(BusinessEntity entity) {
        try {
            businessDao.create(entity);
            return 0;
        } catch (Exception e) {
            logger.error("创建业务分类失败", e);
            throw new BusinessException("创建业务分类失败：" + e.getMessage());
        }
    }

    @Override
    public void updateBusiness(BusinessEntity entity) {
        try {
            businessDao.update(entity);
        } catch (Exception e) {
            logger.error("更新业务分类失败", e);
            throw new BusinessException("更新业务分类失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteBusiness(Integer businessId) {
        try {
            businessDao.delete(businessId);
        } catch (Exception e) {
            logger.error("删除业务分类失败", e);
            throw new BusinessException("删除业务分类失败: " + e.getMessage());
        }
    }
}
