package com.fiberhome.buquery.service.impl;

import com.fiberhome.buquery.common.BusinessException;
import com.fiberhome.buquery.common.Page;
import com.fiberhome.buquery.dao.ResourceBusinessDao;
import com.fiberhome.buquery.dao.ResourceDao;
import com.fiberhome.buquery.dao.ResourceParamDao;
import com.fiberhome.buquery.entity.ResourceBusinessEntity;
import com.fiberhome.buquery.entity.ResourceEntity;
import com.fiberhome.buquery.entity.ResourceParamEntity;
import com.fiberhome.buquery.service.AdminResourceBusinessService;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.sql.SQLException;
import java.util.*;

/**
 * 后台管理资源业务关系服务实现类
 * 提供资源业务关系的增删改查功能
 */
@Service
public class AdminResourceBusinessServiceImpl implements AdminResourceBusinessService {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminResourceBusinessServiceImpl.class);
    
    @Autowired
    private ResourceBusinessDao resourceBusinessDao;
    
    @Autowired
    private ResourceDao resourceDao;
    
    @Autowired
    private ResourceParamDao resourceParamDao;
    
    @Override
    public Map<String, Object> getResourceBusinessResourceList(String keyword, String queryType, String businessIds, Integer pageNo, Integer pageItems) {
        try {
            Page page = new Page();
            page.setPageNo(pageNo != null ? pageNo : 1);
            page.setPageItems(pageItems != null ? pageItems : 10);
            
            // 解析 queryType 参数（可能是 JSON 数组或单个值）
            List<String> queryTypes = parseQueryTypes(queryType);
            
            // 解析 businessIds 参数
            List<Integer> businessIdList = parseBusinessIds(businessIds);
            
            // 如果传入了 queryTypes，先查询支持这些 query_type 的资源编码
            List<String> validResourceCodes = new ArrayList<>();
            if (queryTypes != null && !queryTypes.isEmpty()) {
                validResourceCodes = resourceDao.findResourceCodesByQueryTypes(queryTypes);
                
                // 如果没有匹配的资源，直接返回空结果
                if (validResourceCodes.isEmpty()) {
                    Map<String, Object> result = new HashMap<>();
                    result.put("list", new ArrayList<>());
                    result.put("total", 0L);
                    return result;
                }
            }
            
            // 查询资源列表
            List<ResourceEntity> resourceList;
            long total;
            
            if (!validResourceCodes.isEmpty()) {
                // 只查询有效的资源
                resourceList = resourceDao.getListByResourceCodes(page, keyword, validResourceCodes);
                total = resourceDao.getCountByResourceCodes(keyword, validResourceCodes);
            } else {
                // 不过滤，查询所有资源
                resourceList = resourceDao.getList(page, keyword);
                total = resourceDao.getCount(keyword);
            }
            
            // 为每个资源添加查询参数信息
            List<Map<String, Object>> resultList = new ArrayList<>();
            
            // 批量查询已关联的资源编码（只查询一次，避免循环调用 DAO）
            java.util.Set<String> linkedResourceCodes = new java.util.HashSet<>();
            if (!resourceList.isEmpty() && !businessIdList.isEmpty()) {
                List<String> currentResourceCodes = new ArrayList<>();
                for (ResourceEntity resource : resourceList) {
                    currentResourceCodes.add(resource.getResourceCode());
                }
                linkedResourceCodes = resourceBusinessDao.findLinkedResourceCodesBatch(currentResourceCodes, businessIdList);
            }
            
            for (ResourceEntity resource : resourceList) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", resource.getId());
                item.put("resourceCode", resource.getResourceCode());
                item.put("resourceName", resource.getResourceName());
                item.put("apiUrl", resource.getApiUrl());
                item.put("resultTable", resource.getResultTable());
                item.put("apiRemark", resource.getApiRemark());
                
                // 查询该资源的参数信息
                List<ResourceParamEntity> paramList;
                if (queryTypes != null && !queryTypes.isEmpty()) {
                    // 如果指定了 queryTypes，只返回匹配的
                    paramList = new ArrayList<>();
                    for (String qt : queryTypes) {
                        List<ResourceParamEntity> params = resourceParamDao.getByResourceCodeAndQueryType(resource.getResourceCode(), qt);
                        if (params != null && !params.isEmpty()) {
                            paramList.addAll(params);
                        }
                    }
                } else {
                    paramList = resourceParamDao.getByResourceCode(resource.getResourceCode());
                }
                
                // 提取 query_type 列表
                List<String> resourceQueryTypes = new ArrayList<>();
                if (paramList != null && !paramList.isEmpty()) {
                    for (ResourceParamEntity param : paramList) {
                        if (param.getQueryType() != null && !param.getQueryType().isEmpty()) {
                            resourceQueryTypes.add(param.getQueryType());
                        }
                    }
                }
                item.put("queryTypes", resourceQueryTypes);
                
                // 标记该资源是否已与选中的业务分类关联（从批量查询结果中判断）
                boolean isLinked = linkedResourceCodes.contains(resource.getResourceCode());
                item.put("isLinked", isLinked);
                
                resultList.add(item);
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", resultList);
            result.put("total", total);
            
            return result;
        } catch (SQLException e) {
            logger.error("获取资源列表失败", e);
            throw new BusinessException("获取资源列表失败");
        }
    }
    
    /**
     * 解析 queryType 参数
     * 支持单个值或 JSON 数组格式
     */
    private List<String> parseQueryTypes(String queryType) {
        if (queryType == null || queryType.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        try {
            // 尝试解析为 JSON 数组
            if (queryType.startsWith("[")) {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                return mapper.readValue(queryType, new com.fasterxml.jackson.core.type.TypeReference<List<String>>() {});
            } else {
                // 单个值
                List<String> result = new ArrayList<>();
                result.add(queryType);
                return result;
            }
        } catch (Exception e) {
            logger.warn("解析 queryType 失败：{}", queryType, e);
            return new ArrayList<>();
        }
    }
    
    /**
     * 解析 businessIds 参数（逗号分隔）
     */
    private List<Integer> parseBusinessIds(String businessIds) {
        if (businessIds == null || businessIds.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        try {
            List<Integer> result = new ArrayList<>();
            String[] ids = businessIds.split(",");
            for (String id : ids) {
                if (!id.trim().isEmpty()) {
                    result.add(Integer.valueOf(id.trim()));
                }
            }
            return result;
        } catch (Exception e) {
            logger.warn("解析 businessIds 失败：{}", businessIds, e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public Map<String, Object> getResourceBusinessList(String resourceCode, String businessIds, Integer pageNo, Integer pageItems) {
        try {
            Page page = new Page();
            page.setPageNo(pageNo != null ? pageNo : 1);
            page.setPageItems(pageItems != null ? pageItems : 10);
            
            // 解析 businessIds 参数
            List<Integer> businessIdList = parseBusinessIds(businessIds);
            
            List<ResourceBusinessEntity> list;
            if (businessIdList != null && !businessIdList.isEmpty()) {
                list = resourceBusinessDao.findByResourceCodeAndBusinessIds(resourceCode, businessIdList);
            } else {
                list = resourceBusinessDao.findByResourceCode(resourceCode);
            }
            
            // 分页
            int total = list.size();
            int fromIndex = (page.getPageNo() - 1) * page.getPageItems();
            int toIndex = Math.min(fromIndex + page.getPageItems(), total);
            List<ResourceBusinessEntity> pagedList = fromIndex < total ? list.subList(fromIndex, toIndex) : new ArrayList<>();
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", pagedList);
            result.put("total", (long) total);
            
            return result;
        } catch (SQLException e) {
            logger.error("获取资源业务关系列表失败", e);
            throw new BusinessException("获取资源业务关系列表失败");
        }
    }
    
    @Override
    public ResourceBusinessEntity getResourceBusinessById(Integer id) {
        try {
            List<ResourceBusinessEntity> allList = resourceBusinessDao.findByResourceCode("");
            for (ResourceBusinessEntity entity : allList) {
                if (entity.getId().equals(id)) {
                    return entity;
                }
            }
            return null;
        } catch (SQLException e) {
            logger.error("获取资源业务关系详情失败", e);
            throw new BusinessException("获取资源业务关系详情失败");
        }
    }
    
    @Override
    public void createResourceBusiness(String resourceCode, List<Integer> businessIds) {
        try {
            resourceBusinessDao.deleteByResourceCode(resourceCode);
            
            List<ResourceBusinessEntity> entities = new java.util.ArrayList<>();
            for (Integer businessId : businessIds) {
                ResourceBusinessEntity entity = new ResourceBusinessEntity();
                entity.setResourceCode(resourceCode);
                entity.setBusinessId(businessId);
                entity.setCreateTime(System.currentTimeMillis() / 1000);
                entity.setUpdateTime(System.currentTimeMillis() / 1000);
                entities.add(entity);
            }
            
            resourceBusinessDao.batchInsert(entities);
        } catch (SQLException e) {
            logger.error("创建资源业务关系失败", e);
            throw new BusinessException("创建资源业务关系失败");
        }
    }
    
    @Override
    public void createResourceBusinessBatch(List<String> resourceCodes, List<Integer> businessIds) {
        try {
            // 删除所有资源现有的业务关联
            for (String resourceCode : resourceCodes) {
                resourceBusinessDao.deleteByResourceCode(resourceCode);
            }
            
            // 构建所有关联实体：每个资源 x 每个业务 ID
            List<ResourceBusinessEntity> entities = new java.util.ArrayList<>();
            for (String resourceCode : resourceCodes) {
                for (Integer businessId : businessIds) {
                    ResourceBusinessEntity entity = new ResourceBusinessEntity();
                    entity.setResourceCode(resourceCode);
                    entity.setBusinessId(businessId);
                    entity.setCreateTime(System.currentTimeMillis() / 1000);
                    entity.setUpdateTime(System.currentTimeMillis() / 1000);
                    entities.add(entity);
                }
            }
            
            resourceBusinessDao.batchInsert(entities);
        } catch (SQLException e) {
            logger.error("批量创建资源业务关系失败", e);
            throw new BusinessException("批量创建资源业务关系失败");
        }
    }
    
    @Override
    public void createResourceBusinessFromPairs(List<Map<String, Object>> pairs) {
        try {
            List<ResourceBusinessEntity> entities = new java.util.ArrayList<>();
            long now = System.currentTimeMillis() / 1000;
            Set<String> resourceCodes = new HashSet<>();
            for (Map<String, Object> pair : pairs) {
                ResourceBusinessEntity entity = new ResourceBusinessEntity();
                entity.setResourceCode((String) pair.get("resourceCode"));
                resourceCodes.add(MapUtils.getString(pair,"resourceCode"));
                entity.setBusinessId((Integer) pair.get("businessId"));
                entity.setCreateTime(now);
                entity.setUpdateTime(now);
                entities.add(entity);
            }
            // 删除所有资源现有的业务关联
            for (String resourceCode : resourceCodes) {
                resourceBusinessDao.deleteByResourceCode(resourceCode);
            }
            resourceBusinessDao.batchInsert(entities);
        } catch (SQLException e) {
            logger.error("批量创建资源业务关系失败", e);
            throw new BusinessException("批量创建资源业务关系失败");
        }
    }
    
    @Override
    public void updateResourceBusiness(Integer id, String resourceCode, List<Integer> businessIds) {
        try {
            resourceBusinessDao.deleteByResourceCode(resourceCode);
            
            List<ResourceBusinessEntity> entities = new java.util.ArrayList<>();
            for (Integer businessId : businessIds) {
                ResourceBusinessEntity entity = new ResourceBusinessEntity();
                entity.setResourceCode(resourceCode);
                entity.setBusinessId(businessId);
                entity.setUpdateTime(System.currentTimeMillis() / 1000);
                entities.add(entity);
            }
            
            resourceBusinessDao.batchInsert(entities);
        } catch (SQLException e) {
            logger.error("更新资源业务关系失败", e);
            throw new BusinessException("更新资源业务关系失败");
        }
    }
    
    @Override
    public void updateResourceBusinessBatch(Integer id, List<String> resourceCodes, List<Integer> businessIds) {
        try {
            // 删除所有资源现有的业务关联
            for (String resourceCode : resourceCodes) {
                resourceBusinessDao.deleteByResourceCode(resourceCode);
            }
            
            // 构建所有关联实体：每个资源 x 每个业务 ID
            List<ResourceBusinessEntity> entities = new java.util.ArrayList<>();
            for (String resourceCode : resourceCodes) {
                for (Integer businessId : businessIds) {
                    ResourceBusinessEntity entity = new ResourceBusinessEntity();
                    entity.setResourceCode(resourceCode);
                    entity.setBusinessId(businessId);
                    entity.setUpdateTime(System.currentTimeMillis() / 1000);
                    entities.add(entity);
                }
            }
            
            resourceBusinessDao.batchInsert(entities);
        } catch (SQLException e) {
            logger.error("批量更新资源业务关系失败", e);
            throw new BusinessException("批量更新资源业务关系失败");
        }
    }
    
    @Override
    public void deleteResourceBusiness(Integer id) {
        try {
            resourceBusinessDao.deleteById(id);
        } catch (SQLException e) {
            logger.error("删除资源业务关系失败", e);
            throw new BusinessException("删除资源业务关系失败");
        }
    }

    @Override
    public void deleteByBusinessId(Integer businessId) {
        try {
            resourceBusinessDao.deleteByBusinessId(businessId);
        } catch (SQLException e) {
            logger.error("逻辑删除资源业务关联（根据业务ID)失败", e);
            throw new BusinessException("逻辑删除资源业务关联（根据业务ID)失败");
        }
    }

    @Override
    public void deleteByResourceCode(String resourceCode) {
        try {
            resourceBusinessDao.deleteByResourceCode(resourceCode);
        } catch (SQLException e) {
            logger.error("逻辑删除资源的所有业务关联失败", e);
            throw new BusinessException("逻辑删除资源的所有业务关联失败");
        }
    }
}
