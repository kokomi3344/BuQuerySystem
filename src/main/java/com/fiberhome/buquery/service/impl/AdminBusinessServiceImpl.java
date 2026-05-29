package com.fiberhome.buquery.service.impl;

import com.fiberhome.buquery.common.BusinessException;
import com.fiberhome.buquery.common.Page;
import com.fiberhome.buquery.dao.BusinessDao;
import com.fiberhome.buquery.entity.BusinessEntity;
import com.fiberhome.buquery.service.AdminBusinessService;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台管理业务服务实现类
 * 提供业务分类的增删改查功能
 */
@Service
public class AdminBusinessServiceImpl implements AdminBusinessService {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminBusinessServiceImpl.class);
    
    @Autowired
    private BusinessDao businessDao;
    
    @Override
    public List<BusinessEntity> getBusinessTree() {
        try {
            // 查询所有删除状态为 0 的数据
            List<BusinessEntity> allBusiness = businessDao.findAll();
            
            // 用于存储一级分类的 Map
            Map<String, BusinessEntity> firstLevelMap = new HashMap<>();
            
            // 遍历所有数据，构建树形结构
            for (BusinessEntity entity : allBusiness) {
                String businessFirst = entity.getBusinessFirst();
                String businessSecond = entity.getBusinessSecond();
                String businessThird = entity.getBusinessThird();
                
                // 处理一级分类
                if (!firstLevelMap.containsKey(businessFirst)) {
                    BusinessEntity firstEntity = new BusinessEntity();
                    firstEntity.setBusinessId(entity.getBusinessId());
                    firstEntity.setBusinessFirst(businessFirst);
                    firstEntity.setBusinessFirstName(entity.getBusinessFirstName());
                    firstEntity.setBusinessFirstDescription(entity.getBusinessFirstDescription());
                    firstEntity.setBusinessFirstImage(entity.getBusinessFirstImage());
                    firstEntity.setChildren(new ArrayList<>());
                    firstLevelMap.put(businessFirst, firstEntity);
                }
                
                // 处理二级分类
                BusinessEntity firstEntity = firstLevelMap.get(businessFirst);
                List<BusinessEntity> secondList = firstEntity.getChildren();
                
                BusinessEntity secondEntity = null;
                for (BusinessEntity second : secondList) {
                    if (second.getBusinessSecond().equals(businessSecond)) {
                        secondEntity = second;
                        break;
                    }
                }
                
                if (secondEntity == null) {
                    secondEntity = new BusinessEntity();
                    secondEntity.setBusinessId(entity.getBusinessId());
                    secondEntity.setBusinessSecond(businessSecond);
                    secondEntity.setBusinessSecondName(entity.getBusinessSecondName());
                    secondEntity.setBusinessSecondDescription(entity.getBusinessSecondDescription());
                    secondEntity.setBusinessSecondImage(entity.getBusinessSecondImage());
                    secondEntity.setBusinessSecondBatchBool(entity.getBusinessSecondBatchBool());
                    secondEntity.setChildren(new ArrayList<>());
                    secondList.add(secondEntity);
                }
                
                // 处理三级分类
                List<BusinessEntity> thirdList = secondEntity.getChildren();
                BusinessEntity thirdEntity = new BusinessEntity();
                thirdEntity.setBusinessId(entity.getBusinessId());
                thirdEntity.setBusinessThird(businessThird);
                thirdEntity.setBusinessThirdName(entity.getBusinessThirdName());
                thirdEntity.setBusinessThirdDescription(entity.getBusinessThirdDescription());
                thirdList.add(thirdEntity);
            }
            
            return new ArrayList<>(firstLevelMap.values());
        } catch (Exception e) {
            logger.error("获取业务分类树失败", e);
            throw new BusinessException("获取业务分类树失败");
        }
    }
    
    @Override
    public List<BusinessEntity> getThirdLevel(String businessFirst, String businessSecond) {
        try {
            return businessDao.findThirdLevel(businessFirst, businessSecond);
        } catch (Exception e) {
            logger.error("获取业务三级分类失败", e);
            throw new BusinessException("获取业务三级分类失败");
        }
    }
    
    @Override
    public List<BusinessEntity> getSecondLevel(String businessFirst) {
        try {
            List<BusinessEntity> allBusiness;
            if (StringUtils.isEmpty(businessFirst)) {
                allBusiness = businessDao.findAllDistinctSecondLevel();
            } else {
                allBusiness = businessDao.findSecondLevel(businessFirst);
            }
            
            // 按二级分类编码去重，优先取有描述和图片的记录
            java.util.Map<String, BusinessEntity> uniqueMap = new java.util.HashMap<>();
            for (BusinessEntity entity : allBusiness) {
                String businessSecond = entity.getBusinessSecond();
                
                if (!uniqueMap.containsKey(businessSecond)) {
                    // 如果该编码还没有记录，直接添加
                    uniqueMap.put(businessSecond, entity);
                } else {
                    // 如果已有记录，但当前记录有描述或图片而已有记录没有，则更新
                    BusinessEntity existingEntity = uniqueMap.get(businessSecond);
                    if (StringUtils.isEmpty(existingEntity.getBusinessSecondDescription()) && !StringUtils.isEmpty(entity.getBusinessSecondDescription())) {
                        existingEntity.setBusinessSecondDescription(entity.getBusinessSecondDescription());
                    }
                    if (StringUtils.isEmpty(existingEntity.getBusinessSecondImage()) && !StringUtils.isEmpty(entity.getBusinessSecondImage())) {
                        existingEntity.setBusinessSecondImage(entity.getBusinessSecondImage());
                    }
                }
            }
            
            return new ArrayList<>(uniqueMap.values());
        } catch (Exception e) {
            logger.error("获取业务二级分类失败", e);
            throw new BusinessException("获取业务二级分类失败");
        }
    }
    
    @Override
    public Map<String, Object> getBusinessList(String keyword, Integer pageNo, Integer pageItems,
                                               String businessFirst, String businessSecond, String businessThird) {
        try {
            Page page = new Page();
            page.setPageNo(pageNo != null ? pageNo : 1);
            page.setPageItems(pageItems != null ? pageItems : 10);
            
            List<BusinessEntity> list = businessDao.getList(page, keyword, businessFirst, businessSecond, businessThird);
            long total = businessDao.getCount(keyword, businessFirst, businessSecond, businessThird);
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", list);
            result.put("total", total);
            
            return result;
        } catch (SQLException e) {
            logger.error("获取业务分类列表失败", e);
            throw new BusinessException("获取业务分类列表失败");
        }
    }
    
    @Override
    public BusinessEntity getBusinessById(Integer businessId) {
        try {
            return businessDao.findById(businessId);
        } catch (Exception e) {
            logger.error("获取业务分类详情失败", e);
            throw new BusinessException("获取业务分类详情失败");
        }
    }
    
    @Override
    public List<Map<String, Object>> getUniqueFirstLevel() {
        try {
            List<BusinessEntity> allBusiness = businessDao.findFirstLevel();
            List<Map<String, Object>> result = new ArrayList<>();
            java.util.Map<String, Map<String, Object>> uniqueMap = new java.util.HashMap<>();
            
            for (BusinessEntity entity : allBusiness) {
                String businessFirst = entity.getBusinessFirst();
                
                if (!uniqueMap.containsKey(businessFirst)) {
                    // 如果该编码还没有记录，直接添加
                    Map<String, Object> map = new HashMap<>();
                    map.put("businessFirst", businessFirst);
                    map.put("businessFirstName", entity.getBusinessFirstName());
                    map.put("businessFirstDescription", entity.getBusinessFirstDescription());
                    map.put("businessFirstImage", entity.getBusinessFirstImage());
                    uniqueMap.put(businessFirst, map);
                } else {
                    // 如果已有记录，但当前记录有描述或图片而已有记录没有，则更新
                    Map<String, Object> existingMap = uniqueMap.get(businessFirst);
                    if (StringUtils.isEmpty(MapUtils.getString(existingMap, "businessFirstDescription")) && !StringUtils.isEmpty(entity.getBusinessFirstDescription())) {
                        existingMap.put("businessFirstDescription", entity.getBusinessFirstDescription());
                    }
                    if (StringUtils.isEmpty(MapUtils.getString(existingMap, "businessFirstImage")) && !StringUtils.isEmpty(entity.getBusinessFirstImage())) {
                        existingMap.put("businessFirstImage", entity.getBusinessFirstImage());
                    }
                }
            }
            
            result.addAll(uniqueMap.values());
            return result;
        } catch (SQLException e) {
            logger.error("获取一级分类列表失败", e);
            throw new BusinessException("获取一级分类列表失败");
        }
    }
    
    @Override
    @Transactional
    public void createBusiness(BusinessEntity entity) {
        try {
            long now = System.currentTimeMillis() / 1000;
            entity.setCreateTime(now);
            entity.setUpdateTime(now);
            businessDao.create(entity);
        } catch (SQLException e) {
            logger.error("创建业务分类失败", e);
            throw new BusinessException("创建业务分类失败");
        }
    }
    
    @Override
    @Transactional
    public void createBusinessBatch(List<BusinessEntity> entities) {
        try {
            if (entities == null || entities.isEmpty()) {
                return;
            }
            
            long now = System.currentTimeMillis() / 1000;
            for (BusinessEntity entity : entities) {
                entity.setCreateTime(now);
                entity.setUpdateTime(now);
            }
            
            businessDao.createBatch(entities);
        } catch (SQLException e) {
            logger.error("批量创建业务分类失败", e);
            throw new BusinessException("批量创建业务分类失败");
        }
    }
    
    @Override
    @Transactional
    public void updateBusiness(BusinessEntity entity) {
        try {
            businessDao.update(entity);
        } catch (SQLException e) {
            logger.error("更新业务分类失败", e);
            throw new BusinessException("更新业务分类失败");
        }
    }
    
    @Override
    @Transactional
    public void deleteBusiness(Integer businessId) {
        try {
            businessDao.delete(businessId);
        } catch (SQLException e) {
            logger.error("删除业务分类失败", e);
            throw new BusinessException("删除业务分类失败");
        }
    }
}
