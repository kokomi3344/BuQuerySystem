package com.fiberhome.buquery.service.impl;

import com.fiberhome.buquery.dao.ResourceDao;
import com.fiberhome.buquery.dao.ResourceParamDao;
import com.fiberhome.buquery.dao.ResourceBusinessDao;
import com.fiberhome.buquery.entity.ResourceEntity;
import com.fiberhome.buquery.entity.ResourceParamEntity;
import com.fiberhome.buquery.entity.ResourceBusinessEntity;
import com.fiberhome.buquery.service.ResourceService;
import com.fiberhome.buquery.common.BusinessException;
import com.fiberhome.buquery.common.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ResourceServiceImpl implements ResourceService {

    private static final Logger logger = LoggerFactory.getLogger(ResourceServiceImpl.class);

    @Autowired
    private ResourceDao resourceDao;

    @Autowired
    private ResourceParamDao resourceParamDao;

    @Autowired
    private ResourceBusinessDao resourceBusinessDao;

    @Override
    public Integer createResource(ResourceEntity resource) {
        try {
            return resourceDao.create(resource);
        } catch (SQLException e) {
            logger.error("创建资源失败", e);
            throw new BusinessException("创建资源失败");
        }
    }

    @Override
    public ResourceEntity getResourceById(Integer id) {
        try {
            return resourceDao.getById(id);
        } catch (SQLException e) {
            logger.error("获取资源失败", e);
            throw new BusinessException("获取资源失败");
        }
    }

    @Override
    public ResourceEntity getResourceByCode(String resourceCode) {
        try {
            return resourceDao.getByResourceCode(resourceCode);
        } catch (SQLException e) {
            logger.error("获取资源失败", e);
            throw new BusinessException("获取资源失败");
        }
    }

    @Override
    public ResourceEntity getByResourceCode(String resourceCode) {
        try {
            return resourceDao.getByResourceCode(resourceCode);
        } catch (SQLException e) {
            logger.error("获取资源失败", e);
            throw new BusinessException("获取资源失败");
        }
    }

    @Override
    public List<ResourceEntity> getResourceList(Page page, String keyword) {
        try {
            return resourceDao.getList(page, keyword);
        } catch (SQLException e) {
            logger.error("获取资源列表失败", e);
            throw new BusinessException("获取资源列表失败");
        }
    }

    @Override
    public long getResourceCount(String keyword) {
        try {
            return resourceDao.getCount(keyword);
        } catch (SQLException e) {
            logger.error("获取资源数量失败", e);
            throw new BusinessException("获取资源数量失败");
        }
    }

    @Override
    public void updateResourceStatus(String resourceCode, Integer status) {
        try {
            resourceDao.updateStatus(resourceCode, status);
        } catch (SQLException e) {
            logger.error("更新资源状态失败", e);
            throw new BusinessException("更新资源状态失败");
        }
    }

    @Override
    public List<ResourceEntity> getAllResources() {
        try {
            return resourceDao.getAll();
        } catch (SQLException e) {
            logger.error("获取资源列表失败", e);
            throw new BusinessException("获取资源列表失败");
        }
    }

    @Override
    public List<ResourceBusinessEntity> getResourcesByBusinessId(Integer businessId) {
        try {
            return resourceBusinessDao.findByBusinessId(businessId);
        } catch (SQLException e) {
            logger.error("根据businessId获取资源列表失败", e);
            throw new BusinessException("根据businessId获取资源列表失败");
        }
    }

    @Override
    public void updateResource(ResourceEntity resource) {
        try {
            resourceDao.update(resource);
        } catch (SQLException e) {
            logger.error("更新资源失败", e);
            throw new BusinessException("更新资源失败");
        }
    }

    @Override
    public void deleteResource(Integer id) {
        try {
            resourceDao.delete(id);
        } catch (SQLException e) {
            logger.error("删除资源失败", e);
            throw new BusinessException("删除资源失败");
        }
    }



    @Override
    public Map<String, Object> getResourceDetail(String resourceCode) {
        try {
            ResourceEntity resource = resourceDao.getByResourceCode(resourceCode);

            Map<String, Object> result = new HashMap<>();
            result.put("resource", resource);

            List<ResourceParamEntity> params = resourceParamDao.getByResourceCode(resourceCode);
            result.put("params", params);

            List<ResourceBusinessEntity> businesses = resourceBusinessDao.findByResourceCode(resourceCode);
            result.put("businesses", businesses);

            return result;
        } catch (SQLException e) {
            logger.error("获取资源详情失败", e);
            throw new BusinessException("获取资源详情失败");
        }
    }

    @Override
    public List<ResourceParamEntity> getResourceParams(String resourceCode) {
        try {
            return resourceParamDao.getByResourceCode(resourceCode);
        } catch (SQLException e) {
            logger.error("获取资源参数失败", e);
            throw new BusinessException("获取资源参数失败");
        }
    }

    @Override
    public Integer addResourceParam(ResourceParamEntity param) {
        try {
            return resourceParamDao.create(param);
        } catch (SQLException e) {
            logger.error("新增资源参数失败", e);
            throw new BusinessException("新增资源参数失败");
        }
    }

    @Override
    public void updateResourceParam(ResourceParamEntity param) {
        try {
            resourceParamDao.update(param);
        } catch (SQLException e) {
            logger.error("更新资源参数失败", e);
            throw new BusinessException("更新资源参数失败");
        }
    }

    @Override
    public void deleteResourceParam(Integer id) {
        try {
            resourceParamDao.delete(id);
        } catch (SQLException e) {
            logger.error("删除资源参数失败", e);
            throw new BusinessException("删除资源参数失败");
        }
    }
}
