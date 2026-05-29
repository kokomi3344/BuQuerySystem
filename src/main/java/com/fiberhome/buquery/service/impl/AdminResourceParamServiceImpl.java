package com.fiberhome.buquery.service.impl;

import com.fiberhome.buquery.common.BusinessException;
import com.fiberhome.buquery.common.Page;
import com.fiberhome.buquery.dao.ResourceParamDao;
import com.fiberhome.buquery.entity.ResourceParamEntity;
import com.fiberhome.buquery.service.AdminResourceParamService;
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
 * 后台管理资源参数服务实现类
 * 提供资源参数的增删改查功能
 */
@Service
public class AdminResourceParamServiceImpl implements AdminResourceParamService {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminResourceParamServiceImpl.class);
    
    @Autowired
    private ResourceParamDao resourceParamDao;
    
    @Override
    public Map<String, Object> getResourceParamList(String resourceCode, Integer pageNo, Integer pageItems) {
        try {
            Page page = new Page();
            page.setPageNo(pageNo != null ? pageNo : 1);
            page.setPageItems(pageItems != null ? pageItems : 10);
            
            List<ResourceParamEntity> list = resourceParamDao.getByResourceCode(resourceCode);
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", list);
            result.put("total", list.size());
            
            return result;
        } catch (SQLException e) {
            logger.error("获取资源参数列表失败", e);
            throw new BusinessException("获取资源参数列表失败");
        }
    }
    
    @Override
    public ResourceParamEntity getResourceParamById(Integer id) {
        try {
            return resourceParamDao.getById(id);
        } catch (SQLException e) {
            logger.error("获取资源参数详情失败", e);
            throw new BusinessException("获取资源参数详情失败");
        }
    }
    
    @Override
    @Transactional
    public void createResourceParam(ResourceParamEntity entity) {
        try {
            resourceParamDao.create(entity);
        } catch (SQLException e) {
            logger.error("创建资源参数失败", e);
            throw new BusinessException("创建资源参数失败");
        }
    }
    
    @Override
    @Transactional
    public void updateResourceParam(ResourceParamEntity entity) {
        try {
            resourceParamDao.update(entity);
        } catch (SQLException e) {
            logger.error("更新资源参数失败", e);
            throw new BusinessException("更新资源参数失败");
        }
    }
    
    @Override
    @Transactional
    public void deleteResourceParam(Integer id) {
        try {
            resourceParamDao.delete(id);
        } catch (SQLException e) {
            logger.error("删除资源参数失败", e);
            throw new BusinessException("删除资源参数失败");
        }
    }

    @Override
    @Transactional
    public void deleteByResourceCode(String resourceCode) {
        try {
            resourceParamDao.deleteByResourceCode(resourceCode);
        } catch (SQLException e) {
            logger.error("根据资源编码删除资源参数失败", e);
            throw new BusinessException("根据资源编码删除资源参数失败");
        }
    }
}
