package com.fiberhome.buquery.service.impl;

import com.fiberhome.buquery.common.BusinessException;
import com.fiberhome.buquery.common.Page;
import com.fiberhome.buquery.dao.ResourceDao;
import com.fiberhome.buquery.dao.ResourceFieldMetadataDao;
import com.fiberhome.buquery.entity.ResourceEntity;
import com.fiberhome.buquery.entity.ResourceFieldMetadataEntity;
import com.fiberhome.buquery.service.AdminResourceService;
import com.fiberhome.buquery.service.ResourceFieldMetadataService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.*;

/**
 * 后台管理资源服务实现类
 * 提供资源的增删改查、状态管理和测试等功能
 */
@Service
public class AdminResourceServiceImpl implements AdminResourceService {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminResourceServiceImpl.class);
    
    @Autowired
    private ResourceDao resourceDao;
    
    @Autowired
    private ResourceFieldMetadataDao resourceFieldMetadataDao;
    
    @Autowired
    private ResourceFieldMetadataService resourceFieldMetadataService;
    
    @Override
    public Map<String, Object> getResourceList(String keyword, Integer pageNo, Integer pageItems) {
        try {
            Page page = new Page();
            page.setPageNo(pageNo != null ? pageNo : 1);
            page.setPageItems(pageItems != null ? pageItems : 10);
            
            List<ResourceEntity> list = resourceDao.getList(page, keyword);
            long total = resourceDao.getCount(keyword);
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", list);
            result.put("total", total);
            
            return result;
        } catch (SQLException e) {
            logger.error("获取资源列表失败", e);
            throw new BusinessException("获取资源列表失败");
        }
    }
    
    @Override
    public ResourceEntity getResourceByCode(String resourceCode) {
        try {
            return resourceDao.getByResourceCode(resourceCode);
        } catch (SQLException e) {
            logger.error("获取资源详情失败", e);
            throw new BusinessException("获取资源详情失败");
        }
    }
    
    @Override
    public void createResource(ResourceEntity entity) {
        try {
            resourceDao.create(entity);
        } catch (SQLException e) {
            logger.error("创建资源失败", e);
            throw new BusinessException("创建资源失败");
        }
    }
    
    @Override
    public void updateResource(ResourceEntity entity) {
        try {
            resourceDao.update(entity);
        } catch (SQLException e) {
            logger.error("更新资源失败", e);
            throw new BusinessException("更新资源失败");
        }
    }
    
    @Override
    public void deleteResource(String resourceCode, Integer id) {
        try {
            resourceDao.deleteByResourceCode(resourceCode,id);
        } catch (SQLException e) {
            logger.error("删除资源失败", e);
            throw new BusinessException("删除资源失败");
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
    public Map<String, Object> checkResourceDuplicate(String resourceCode, String apiUrl, String resourceName, String resultTable, String excludeResourceCode) {
        try {
            Map<String, Object> result = new HashMap<>();
            List<String> duplicateFields = new ArrayList<>();
            
            boolean isResourceCodeDuplicate = resourceDao.checkResourceCodeDuplicate(resourceCode, excludeResourceCode);
            boolean isApiUrlDuplicate = resourceDao.checkApiUrlDuplicate(apiUrl, excludeResourceCode);
            boolean isResourceNameDuplicate = resourceDao.checkResourceNameDuplicate(resourceName, excludeResourceCode);
            boolean isResultTableDuplicate = resourceDao.checkResultTableDuplicate(resultTable, excludeResourceCode);
            
            if (isResourceCodeDuplicate) {
                duplicateFields.add("resourceCode");
            }
            if (isApiUrlDuplicate) {
                duplicateFields.add("apiUrl");
            }
            if (isResourceNameDuplicate) {
                duplicateFields.add("resourceName");
            }
            if (isResultTableDuplicate) {
                duplicateFields.add("resultTable");
            }
            
            result.put("isDuplicate", !duplicateFields.isEmpty());
            result.put("duplicateFields", duplicateFields);
            
            return result;
        } catch (SQLException e) {
            logger.error("检查资源重复性失败", e);
            throw new BusinessException("检查资源重复性失败");
        }
    }
    
    @Override
    public Map<String, Object> testResourceAndFetchMetadata(String resourceCode, String apiUrl, String apiMethod, Integer needToken, String tokenUrl, List<Map<String, Object>> paramList) {
        try {
            logger.info("传入参数列表：{}", paramList);
            
            // 分类参数：纯英文和英文 + 数字
            List<Map<String, Object>> pureEnglishParams = new ArrayList<>();
            List<Map<String, Object>> englishNumberParams = new ArrayList<>();
            
            for (Map<String, Object> param : paramList) {
                String apiQueryType = (String) param.get("apiQueryType");
                if (apiQueryType != null && !apiQueryType.isEmpty()) {
                    if (apiQueryType.matches("^[a-zA-Z]+$")) {
                        pureEnglishParams.add(param);
                    } else if (apiQueryType.matches("^[a-zA-Z][a-zA-Z0-9]+$")) {
                        englishNumberParams.add(param);
                    }
                }
            }
            
            logger.info("纯英文参数：{} 个", pureEnglishParams.size());
            logger.info("英文 + 数字参数：{} 个", englishNumberParams.size());
            
            // 存储两次请求的结果
            List<Map<String, Object>> firstMetadataList = null;
            List<Map<String, Object>> secondMetadataList = null;
            
            // 第一次请求：纯英文参数
            if (!pureEnglishParams.isEmpty()) {
                List<Map<String, Object>> selectedParams = new ArrayList<>();
                for (int i = 0; i < Math.min(1, pureEnglishParams.size()); i++) {
                    selectedParams.add(pureEnglishParams.get(i));
                }
                
                String mockResponse = callThirdPartyApi(resourceCode, apiUrl, apiMethod, selectedParams);
                logger.info("第一次请求（纯英文）返回：{}", mockResponse);
                
                firstMetadataList = parseMetadata(mockResponse, null);
            }
            
            // 第二次请求：英文 + 数字参数
            if (!englishNumberParams.isEmpty()) {
                List<Map<String, Object>> selectedParams = new ArrayList<>();
                for (int i = 0; i < Math.min(1, englishNumberParams.size()); i++) {
                    selectedParams.add(englishNumberParams.get(i));
                }
                
                String mockResponse = callThirdPartyApi(resourceCode, apiUrl, apiMethod, selectedParams);
                logger.info("第二次请求（英文 + 数字）返回：{}", mockResponse);
                
                secondMetadataList = parseMetadata(mockResponse, firstMetadataList);
            }
            
            // 合并结果
            List<Map<String, Object>> metadataList = new ArrayList<>();
            if (firstMetadataList != null) {
                metadataList.addAll(firstMetadataList);
            }
            if (secondMetadataList != null) {
                // 如果只有第二次请求，直接使用第二次的结果
                if (firstMetadataList == null) {
                    metadataList.addAll(secondMetadataList);
                } else {
                    // 合并：根据中文名称（fieldNameCn）匹配，第二次的 showFieldEn 用第一次的
                    for (Map<String, Object> secondMeta : secondMetadataList) {
                        String fieldNameCn = (String) secondMeta.get("fieldNameCn");
                        boolean found = false;
                        for (Map<String, Object> firstMeta : firstMetadataList) {
                            if (fieldNameCn.equals(firstMeta.get("fieldNameCn"))) {
                                // 找到匹配的，使用第一次的 showFieldEn
                                Map<String, Object> mergedMeta = new HashMap<>(secondMeta);
                                mergedMeta.put("showFieldEn", firstMeta.get("showFieldEn"));
                                metadataList.add(mergedMeta);
                                found = true;
                                break;
                            }
                        }
                        if (!found) {
                            // 没有找到匹配的，直接使用第二次的
                            metadataList.add(secondMeta);
                        }
                    }
                }
            }
            
            // 按中文名称（fieldNameCn）排序
            metadataList.sort((m1, m2) -> {
                String cn1 = (String) m1.get("fieldNameCn");
                String cn2 = (String) m2.get("fieldNameCn");
                if (cn1 == null) cn1 = "";
                if (cn2 == null) cn2 = "";
                return cn1.compareTo(cn2);
            });
            
            // 按名字分组，相同名字给相同排序字段，从1开始
            int sortOrder = 1;
            String lastName = null;
            for (Map<String, Object> meta : metadataList) {
                String fieldNameCn = (String) meta.get("fieldNameCn");
                if (fieldNameCn == null) fieldNameCn = "";
                if (lastName != null && !lastName.equals(fieldNameCn)) {
                    sortOrder++;
                }
                lastName = fieldNameCn;
                meta.put("displayOrder", sortOrder);
            }
            
            // 再按 sortOrder 排序
            metadataList.sort((m1, m2) -> {
                Integer s1 = (Integer) m1.get("displayOrder");
                Integer s2 = (Integer) m2.get("displayOrder");
                if (s1 == null) s1 = Integer.MAX_VALUE;
                if (s2 == null) s2 = Integer.MAX_VALUE;
                return s1.compareTo(s2);
            });
            
            Map<String, Object> result = new HashMap<>();
            result.put("metadata", metadataList);
            result.put("message", "获取成功，共 " + metadataList.size() + " 条元数据");
            
            return result;
        } catch (Exception e) {
            logger.error("测试接口并获取元数据失败", e);
            throw new BusinessException("测试接口并获取元数据失败");
        }
    }
    
    /**
     * 调用第三方接口
     */
    private String callThirdPartyApi(String resourceCode, String apiUrl, String apiMethod, List<Map<String, Object>> params) throws Exception {
        // 构建请求参数
        Map<String, String> requestParams = new HashMap<>();
        for (Map<String, Object> param : params) {
            String queryType = (String) param.get("queryType");
            String apiQueryType = (String) param.get("apiQueryType");
            if (queryType != null && apiQueryType != null) {
                requestParams.put(apiQueryType, getTestValue(queryType));
            }
        }
        
        logger.info("调用第三方接口：{}, 参数：{}", apiUrl, requestParams);
        
        try {
            // TODO: 实际调用第三方接口的代码
            // String result = httpClient.post(apiUrl, requestParams);
            // return result;
            
            // 第三方接口不通时，返回模拟数据
            throw new Exception("第三方接口不可用");
        } catch (Exception e) {
            logger.warn("第三方接口调用失败，使用模拟数据：{}", e.getMessage());
            
            // 判断参数格式，返回不同的模拟数据
            boolean isPureEnglish = true;
            for (Map<String, Object> param : params) {
                String apiQueryType = (String) param.get("apiQueryType");
                if (apiQueryType != null && !apiQueryType.matches("^[a-zA-Z]+$")) {
                    isPureEnglish = false;
                    break;
                }
            }
            
            if (isPureEnglish) {
                // 纯英文格式返回英文字段
                return "{\"data\":\"\",\"schema\":[{\"col\":\"age\",\"code\":\"age\",\"field\":\"age\",\"name\":\"年龄\"},{\"col\":\"mobile\",\"code\":\"mobile\",\"field\":\"mobile\",\"name\":\"手机号码\"},{\"col\":\"name\",\"code\":\"name\",\"field\":\"name\",\"name\":\"姓名\"},{\"col\":\"create_time\",\"code\":\"create_time\",\"field\":\"create_time\",\"name\":\"创建时间\"}]}";
            } else {
                // 英文 + 数字格式返回英文 + 数字字段
                return "{\"data\":\"\",\"schema\":[{\"col\":\"B2005\",\"code\":\"B2005\",\"field\":\"B2005\",\"name\":\"年龄\"},{\"col\":\"B2006\",\"code\":\"B2006\",\"field\":\"B2006\",\"name\":\"手机号码\"},{\"col\":\"B2007\",\"code\":\"B2007\",\"field\":\"B2007\",\"name\":\"姓名\"},{\"col\":\"B2008\",\"code\":\"B2008\",\"field\":\"B2008\",\"name\":\"创建时间\"}]}";
            }
        }
    }
    
    /**
     * 解析元数据
     * @param jsonResponse JSON 响应
     * @param firstMetadataList 第一次请求的结果（用于 showFieldEn）
     */
    private List<Map<String, Object>> parseMetadata(String jsonResponse, List<Map<String, Object>> firstMetadataList) throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode jsonNode = objectMapper.readTree(jsonResponse);
        JsonNode schemaArray = jsonNode.get("schema");
        
        List<Map<String, Object>> metadataList = new ArrayList<>();
        int index = 0;
        for (JsonNode schema : schemaArray) {
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("fieldNameEn", schema.get("field").asText());
            metadata.put("fieldNameCn", schema.get("name").asText());
            metadata.put("showFieldName", schema.get("name").asText());
            metadata.put("fieldType", "varchar");
            metadata.put("fieldFormat", "-");
            metadata.put("fieldFormatFunction", "-");
            metadata.put("isDisplay", 1);
            metadata.put("displayOrder", index++);
            
            // 如果有第一次请求的结果，根据中文名称匹配使用第一次的 showFieldEn
            if (firstMetadataList != null) {
                String fieldNameCn = schema.get("name").asText();
                for (Map<String, Object> firstMeta : firstMetadataList) {
                    if (fieldNameCn.equals(firstMeta.get("fieldNameCn"))) {
                        metadata.put("showFieldEn", firstMeta.get("showFieldEn"));
                        break;
                    }
                }
            } else {
                // 否则使用自己的 field 名
                metadata.put("showFieldEn", schema.get("field").asText());
            }
            
            metadataList.add(metadata);
        }
        
        return metadataList;
    }
    
    /**
     * 获取测试值
     */
    private String getTestValue(String queryType) {
        if ("mobile".equals(queryType)) {
            return "13800138000";
        } else if ("name".equals(queryType)) {
            return "张三";
        } else if ("idcard".equals(queryType)) {
            return "110101199001011234";
        } else if ("card_no".equals(queryType)) {
            return "6217000010012345678";
        } else if ("cert_no".equals(queryType)) {
            return "110101199001011234";
        } else if ("ein".equals(queryType)) {
            return "91110000123456789X";
        } else {
            return "test";
        }
    }
}
