package com.fiberhome.buquery.controller;

import com.fiberhome.buquery.common.ApiResult;
import com.fiberhome.buquery.common.BusinessException;
import com.fiberhome.buquery.entity.*;
import com.fiberhome.buquery.service.*;
import com.fiberhome.buquery.util.RsaUtil;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台管理控制器
 * 提供资源、参数、业务关系、元数据、字典和任务的管理接口
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Value("${buquery.encrypt.enabled:true}")
    private boolean encryptEnabled;
    
    @Autowired
    private AdminResourceService adminResourceService;
    
    @Autowired
    private AdminResourceParamService adminResourceParamService;
    
    @Autowired
    private AdminResourceBusinessService adminResourceBusinessService;
    
    @Autowired
    private AdminBusinessService adminBusinessService;
    
    @Autowired
    private AdminMetadataService adminMetadataService;
    
    @Autowired
    private AdminDictionaryService adminDictionaryService;
    

    
    @Autowired
    private ResourceFieldMetadataService resourceFieldMetadataService;
    
    @GetMapping("/publicKey")
    public ApiResult getPublicKey() {
        return ApiResult.ok(RsaUtil.getPublicKeyBase64());
    }

    @GetMapping("/encryptEnabled")
    public ApiResult getEncryptEnabled() {
        return ApiResult.ok(encryptEnabled);
    }
    
    // ==================== 资源管理 ====================
    
    @GetMapping("/resource/list")
    public ApiResult getResourceList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "1") Integer pageNo,
            @RequestParam(required = false, defaultValue = "10") Integer pageItems) {
        try {
            Map<String, Object> result = adminResourceService.getResourceList(keyword, pageNo, pageItems);
            return ApiResult.ok(result);
        } catch (Exception e) {
            logger.error("获取资源列表失败", e);
            return ApiResult.error("获取资源列表失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/resource/detail")
    public ApiResult getResourceDetail(@RequestParam String resourceCode) {
        try {
            ResourceEntity entity = adminResourceService.getResourceByCode(resourceCode);
            return ApiResult.ok(entity);
        } catch (Exception e) {
            logger.error("获取资源详情失败", e);
            return ApiResult.error("获取资源详情失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/resource/test")
    public ApiResult testResource(@RequestBody Map<String, Object> params) {
        try {
            String resourceCode = (String) params.get("resourceCode");
            String apiUrl = (String) params.get("apiUrl");
            String apiMethod = (String) params.get("apiMethod");
            Integer needToken = (Integer) params.get("needToken");
            String tokenUrl = (String) params.get("tokenUrl");
            List<Map<String, Object>> paramList = (List<Map<String, Object>>) params.get("params");
            
            Map<String, Object> result = adminResourceService.testResourceAndFetchMetadata(
                resourceCode, apiUrl, apiMethod, needToken, tokenUrl, paramList);
            return ApiResult.ok(result);
        } catch (Exception e) {
            logger.error("测试接口失败", e);
            return ApiResult.error("测试接口失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/resource/create")
    public ApiResult createResource(@RequestBody ResourceEntity entity) {
        try {
            entity.setCreateTime(System.currentTimeMillis() / 1000);
            entity.setStatus(1);
            adminResourceService.createResource(entity);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("创建资源失败", e);
            return ApiResult.error("创建资源失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/resource/update")
    public ApiResult updateResource(@RequestBody ResourceEntity entity) {
        try {
            entity.setUpdateTime(System.currentTimeMillis() / 1000);
            adminResourceService.updateResource(entity);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("更新资源失败", e);
            return ApiResult.error("更新资源失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/resource/delete")
    public ApiResult deleteResource(@RequestBody Map<String, Object> params) {
        try {
            String resourceCode = MapUtils.getString(params, "resourceCode");
            Integer id = MapUtils.getInteger(params, "id");
            adminResourceService.deleteResource(resourceCode, id);
            adminResourceParamService.deleteByResourceCode(resourceCode);
            adminResourceBusinessService.deleteByResourceCode(resourceCode);
            resourceFieldMetadataService.deleteMetadataByResourceCode(resourceCode);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("删除资源失败", e);
            return ApiResult.error("删除资源失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/resource/updateStatus")
    public ApiResult updateResourceStatus(@RequestBody Map<String, Object> params) {
        try {
            String resourceCode = MapUtils.getString(params, "resourceCode");
            Integer status = MapUtils.getInteger(params, "status");
            adminResourceService.updateResourceStatus(resourceCode, status);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("更新资源状态失败", e);
            return ApiResult.error("更新资源状态失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/resource/checkDuplicate")
    public ApiResult checkResourceDuplicate(@RequestBody Map<String, Object> params) {
        try {
            String resourceCode = MapUtils.getString(params, "resourceCode");
            String apiUrl = MapUtils.getString(params, "apiUrl");
            String resourceName = MapUtils.getString(params, "resourceName");
            String resultTable = MapUtils.getString(params, "resultTable");
            String excludeResourceCode = MapUtils.getString(params, "excludeResourceCode");
            
            Map<String, Object> result = adminResourceService.checkResourceDuplicate(resourceCode, apiUrl, resourceName, resultTable, excludeResourceCode);
            return ApiResult.ok(result);
        } catch (Exception e) {
            logger.error("校验资源重复性失败", e);
            return ApiResult.error("校验资源重复性失败：" + e.getMessage());
        }
    }
    
    // ==================== 资源参数管理 ====================
    
    @GetMapping("/resource-param/list")
    public ApiResult getResourceParamList(
            @RequestParam(required = false) String resourceCode,
            @RequestParam(required = false, defaultValue = "1") Integer pageNo,
            @RequestParam(required = false, defaultValue = "10") Integer pageItems) {
        try {
            Map<String, Object> result = adminResourceParamService.getResourceParamList(resourceCode, pageNo, pageItems);
            return ApiResult.ok(result);
        } catch (Exception e) {
            logger.error("获取资源参数列表失败", e);
            return ApiResult.error("获取资源参数列表失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/resource-param/detail")
    public ApiResult getResourceParamDetail(@RequestParam Integer id) {
        try {
            ResourceParamEntity entity = adminResourceParamService.getResourceParamById(id);
            return ApiResult.ok(entity);
        } catch (Exception e) {
            logger.error("获取资源参数详情失败", e);
            return ApiResult.error("获取资源参数详情失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/resource-param/create")
    public ApiResult createResourceParam(@RequestBody ResourceParamEntity entity) {
        try {
            adminResourceParamService.createResourceParam(entity);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("创建资源参数失败", e);
            return ApiResult.error("创建资源参数失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/resource-param/update")
    public ApiResult updateResourceParam(@RequestBody ResourceParamEntity entity) {
        try {
            adminResourceParamService.updateResourceParam(entity);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("更新资源参数失败", e);
            return ApiResult.error("更新资源参数失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/resource-param/delete")
    public ApiResult deleteResourceParam(@RequestBody Map<String, Object> params) {
        try {
            Integer id = MapUtils.getInteger(params, "id");
            adminResourceParamService.deleteResourceParam(id);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("删除资源参数失败", e);
            return ApiResult.error("删除资源参数失败：" + e.getMessage());
        }
    }
    
    // ==================== 资源业务关系管理 ====================
    
    /**
     * 获取资源列表（用于资源业务关系弹窗）
     * 查询所有非删除、非禁用状态的资源，包含查询参数信息
     */
    @GetMapping("/resource-business/resource-list")
    public ApiResult getResourceBusinessResourceList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String queryType,
            @RequestParam(required = false) String businessIds,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageItems) {
        try {
            Map<String, Object> result = adminResourceBusinessService.getResourceBusinessResourceList(keyword, queryType, businessIds, pageNo, pageItems);
            return ApiResult.ok(result);
        } catch (Exception e) {
            logger.error("获取资源列表失败", e);
            return ApiResult.error("获取资源列表失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/resource-business/list")
    public ApiResult getResourceBusinessList(
            @RequestParam(required = false) String resourceCode,
            @RequestParam(required = false) String businessIds,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageItems) {
        try {
            Map<String, Object> result = adminResourceBusinessService.getResourceBusinessList(resourceCode, businessIds, pageNo, pageItems);
            return ApiResult.ok(result);
        } catch (Exception e) {
            logger.error("获取资源业务关系列表失败", e);
            return ApiResult.error("获取资源业务关系列表失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/resource-business/detail")
    public ApiResult getResourceBusinessDetail(@RequestParam Integer id) {
        try {
            ResourceBusinessEntity entity = adminResourceBusinessService.getResourceBusinessById(id);
            return ApiResult.ok(entity);
        } catch (Exception e) {
            logger.error("获取资源业务关系详情失败", e);
            return ApiResult.error("获取资源业务关系详情失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/resource-business/create")
    public ApiResult createResourceBusiness(@RequestBody Map<String, Object> params) {
        try {
            if (params.containsKey("pairs")) {
                List<Map<String, Object>> pairs = (List<Map<String, Object>>) params.get("pairs");
                adminResourceBusinessService.createResourceBusinessFromPairs(pairs);
            } else {
                Object resourceCodeObj = params.get("resourceCodes");
                List<Integer> businessIds = (List<Integer>) params.get("businessIds");
                
                if (resourceCodeObj instanceof List) {
                    List<String> resourceCodes = (List<String>) resourceCodeObj;
                    adminResourceBusinessService.createResourceBusinessBatch(resourceCodes, businessIds);
                } else {
                    String resourceCode = (String) resourceCodeObj;
                    adminResourceBusinessService.createResourceBusiness(resourceCode, businessIds);
                }
            }
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("创建资源业务关系失败", e);
            return ApiResult.error("创建资源业务关系失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/resource-business/update")
    public ApiResult updateResourceBusiness(@RequestBody Map<String, Object> params) {
        try {
            Integer id = (Integer) params.get("id");
            Object resourceCodeObj = params.get("resourceCode");
            List<Integer> businessIds = (List<Integer>) params.get("businessIds");
            
            // 支持单个资源或多个资源
            if (resourceCodeObj instanceof List) {
                List<String> resourceCodes = (List<String>) resourceCodeObj;
                adminResourceBusinessService.updateResourceBusinessBatch(id, resourceCodes, businessIds);
            } else {
                String resourceCode = (String) resourceCodeObj;
                adminResourceBusinessService.updateResourceBusiness(id, resourceCode, businessIds);
            }
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("更新资源业务关系失败", e);
            return ApiResult.error("更新资源业务关系失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/resource-business/delete")
    public ApiResult deleteResourceBusiness(@RequestBody Map<String, Object> params) {
        try {
            Integer id = MapUtils.getInteger(params, "id");
            adminResourceBusinessService.deleteResourceBusiness(id);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("删除资源业务关系失败", e);
            return ApiResult.error("删除资源业务关系失败：" + e.getMessage());
        }
    }
    
    // ==================== 业务管理 ====================
    
    @GetMapping("/business/tree")
    public ApiResult getBusinessTree() {
        try {
            List<BusinessEntity> list = adminBusinessService.getBusinessTree();
            return ApiResult.ok(list);
        } catch (Exception e) {
            logger.error("获取业务分类树失败", e);
            return ApiResult.error("获取业务分类树失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/business/detail")
    public ApiResult getBusinessDetail(@RequestParam Integer businessId) {
        try {
            BusinessEntity entity = adminBusinessService.getBusinessById(businessId);
            return ApiResult.ok(entity);
        } catch (Exception e) {
            logger.error("获取业务分类详情失败", e);
            return ApiResult.error("获取业务分类详情失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/business/thirdLevel")
    public ApiResult getThirdLevel(
            @RequestParam(required = false) String businessFirst,
            @RequestParam(required = false) String businessSecond) {
        try {
            List<BusinessEntity> list = adminBusinessService.getThirdLevel(businessFirst, businessSecond);
            return ApiResult.ok(list);
        } catch (Exception e) {
            logger.error("获取三级业务分类失败", e);
            return ApiResult.error("获取三级业务分类失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/business/secondLevel")
    public ApiResult getSecondLevel(
            @RequestParam(required = false) String businessFirst) {
        try {
            List<BusinessEntity> list = adminBusinessService.getSecondLevel(businessFirst);
            return ApiResult.ok(list);
        } catch (Exception e) {
            logger.error("获取二级业务分类失败", e);
            return ApiResult.error("获取二级业务分类失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/business/list")
    public ApiResult getBusinessList(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageItems,
            @RequestParam(required = false) String businessFirst,
            @RequestParam(required = false) String businessSecond,
            @RequestParam(required = false) String businessThird) {
        try {
            Map<String, Object> result = adminBusinessService.getBusinessList(keyword, pageNo, pageItems, businessFirst, businessSecond, businessThird);
            return ApiResult.ok(result);
        } catch (Exception e) {
            logger.error("获取业务分类列表失败", e);
            return ApiResult.error("获取业务分类列表失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/business/firstLevel/unique")
    public ApiResult getUniqueFirstLevel() {
        try {
            List<Map<String, Object>> result = adminBusinessService.getUniqueFirstLevel();
            return ApiResult.ok(result);
        } catch (Exception e) {
            logger.error("获取一级分类列表失败", e);
            return ApiResult.error("获取一级分类列表失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/business/create")
    public ApiResult createBusiness(@RequestBody Map<String, Object> params) {
        try {
            // 判断是否是批量提交（包含 list 参数）
            if (params.containsKey("list")) {
                List<Map<String, Object>> list = (List<Map<String, Object>>) params.get("list");
                if (list == null || list.isEmpty()) {
                    return ApiResult.error("没有要保存的数据");
                }
                
                List<BusinessEntity> entities = new ArrayList<>();
                for (Map<String, Object> item : list) {
                    entities.add(buildBusinessEntity(item));
                }
                
                adminBusinessService.createBusinessBatch(entities);
            } else {
                // 单个创建（兼容旧调用方式）
                BusinessEntity entity = buildBusinessEntity(params);
                adminBusinessService.createBusiness(entity);
            }
            
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("创建业务分类失败", e);
            return ApiResult.error("创建业务分类失败：" + e.getMessage());
        }
    }
    
    /**
     * 构建业务分类实体
     */
    private BusinessEntity buildBusinessEntity(Map<String, Object> params) {
        BusinessEntity entity = new BusinessEntity();
        entity.setBusinessFirst(MapUtils.getString(params, "businessFirst"));
        entity.setBusinessFirstName(MapUtils.getString(params, "businessFirstName"));
        entity.setBusinessFirstDescription(MapUtils.getString(params, "businessFirstDescription"));
        entity.setBusinessFirstImage(MapUtils.getString(params, "businessFirstImage"));
        entity.setBusinessSecond(MapUtils.getString(params, "businessSecond"));
        entity.setBusinessSecondName(MapUtils.getString(params, "businessSecondName"));
        entity.setBusinessSecondDescription(MapUtils.getString(params, "businessSecondDescription"));
        entity.setBusinessSecondImage(MapUtils.getString(params, "businessSecondImage"));
        entity.setBusinessSecondBatchBool(MapUtils.getInteger(params, "businessSecondBatchBool", 0));
        entity.setBusinessThird(MapUtils.getString(params, "businessThird"));
        entity.setBusinessThirdName(MapUtils.getString(params, "businessThirdName"));
        entity.setBusinessThirdDescription(MapUtils.getString(params, "businessThirdDescription"));
        entity.setCreateTime(System.currentTimeMillis() / 1000);
        entity.setUpdateTime(System.currentTimeMillis() / 1000);
        entity.setDeleteFlag(0);
        return entity;
    }
    
    @PostMapping("/business/update")
    public ApiResult updateBusiness(@RequestBody Map<String, Object> params) {
        try {
            BusinessEntity entity = new BusinessEntity();
            entity.setBusinessId(MapUtils.getInteger(params, "businessId"));
            entity.setBusinessFirst(MapUtils.getString(params, "businessFirst"));
            entity.setBusinessFirstName(MapUtils.getString(params, "businessFirstName"));
            entity.setBusinessFirstDescription(MapUtils.getString(params, "businessFirstDescription"));
            entity.setBusinessFirstImage(MapUtils.getString(params, "businessFirstImage"));
            entity.setBusinessSecond(MapUtils.getString(params, "businessSecond"));
            entity.setBusinessSecondName(MapUtils.getString(params, "businessSecondName"));
            entity.setBusinessSecondDescription(MapUtils.getString(params, "businessSecondDescription"));
            entity.setBusinessSecondImage(MapUtils.getString(params, "businessSecondImage"));
            entity.setBusinessSecondBatchBool(MapUtils.getInteger(params, "businessSecondBatchBool", 0));
            entity.setBusinessThird(MapUtils.getString(params, "businessThird"));
            entity.setBusinessThirdName(MapUtils.getString(params, "businessThirdName"));
            entity.setBusinessThirdDescription(MapUtils.getString(params, "businessThirdDescription"));
            entity.setUpdateTime(System.currentTimeMillis() / 1000);
            
            adminBusinessService.updateBusiness(entity);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("更新业务分类失败", e);
            return ApiResult.error("更新业务分类失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/business/delete")
    public ApiResult deleteBusiness(@RequestBody Map<String, Object> params) {
        try {
            Integer businessId = MapUtils.getInteger(params, "businessId");
            adminBusinessService.deleteBusiness(businessId);
            adminResourceBusinessService.deleteByBusinessId(businessId);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("删除业务分类失败", e);
            return ApiResult.error("删除业务分类失败：" + e.getMessage());
        }
    }
    
    // ==================== 元数据管理 ====================
    
    @GetMapping("/metadata/list")
    public ApiResult getMetadataList(
            @RequestParam(required = false) String resourceCode,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageItems) {
        try {
            Map<String, Object> result = adminMetadataService.getMetadataList(resourceCode, pageNo, pageItems);
            return ApiResult.ok(result);
        } catch (Exception e) {
            logger.error("获取元数据列表失败", e);
            return ApiResult.error("获取元数据列表失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/metadata/detail")
    public ApiResult getMetadataDetail(@RequestParam Integer id) {
        try {
            ResourceFieldMetadataEntity entity = adminMetadataService.getMetadataById(id);
            return ApiResult.ok(entity);
        } catch (Exception e) {
            logger.error("获取元数据详情失败", e);
            return ApiResult.error("获取元数据详情失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/metadata/create")
    public ApiResult createMetadata(@RequestBody ResourceFieldMetadataEntity entity) {
        try {
            adminMetadataService.createMetadata(entity);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("创建元数据失败", e);
            return ApiResult.error("创建元数据失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/metadata/update")
    public ApiResult updateMetadata(@RequestBody ResourceFieldMetadataEntity entity) {
        try {
            adminMetadataService.updateMetadata(entity);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("更新元数据失败", e);
            return ApiResult.error("更新元数据失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/metadata/delete")
    public ApiResult deleteMetadata(@RequestBody Map<String, Object> params) {
        try {
            Integer id = MapUtils.getInteger(params, "id");
            adminMetadataService.deleteMetadata(id);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("删除元数据失败", e);
            return ApiResult.error("删除元数据失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/metadata/deleteByFieldNameCn")
    public ApiResult deleteMetadataByFieldNameCn(@RequestBody Map<String, Object> params) {
        try {
            String fieldNameCn = MapUtils.getString(params, "fieldNameCn");
            adminMetadataService.deleteMetadataByFieldNameCn(fieldNameCn);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("删除元数据失败", e);
            return ApiResult.error("删除元数据失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/metadata/batchSave")
    public ApiResult batchSaveMetadata(@RequestBody Map<String, Object> params) {
        try {
            String resourceCode = MapUtils.getString(params, "resourceCode");
            String resultTable = MapUtils.getString(params, "resultTable");
            List<Map<String, Object>> metadataList = (List<Map<String, Object>>) params.get("metadata");
            adminMetadataService.batchSaveMetadata(resourceCode, resultTable, metadataList);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("批量保存元数据失败", e);
            return ApiResult.error("批量保存元数据失败：" + e.getMessage());
        }
    }
    
    // ==================== 字典管理 ====================
    
    @GetMapping("/dictionary/list")
    public ApiResult getDictionaryList(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageItems) {
        try {
            Map<String, Object> result = adminDictionaryService.getDictionaryList(keyword, pageNo, pageItems);
            return ApiResult.ok(result);
        } catch (Exception e) {
            logger.error("获取字典列表失败", e);
            return ApiResult.error("获取字典列表失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/dictionary/detail")
    public ApiResult getDictionaryDetail(@RequestParam Integer id) {
        try {
            DictionaryEntity entity = adminDictionaryService.getDictionaryById(id);
            return ApiResult.ok(entity);
        } catch (Exception e) {
            logger.error("获取字典详情失败", e);
            return ApiResult.error("获取字典详情失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/dictionary/create")
    public ApiResult createDictionary(@RequestBody DictionaryEntity entity) {
        try {
            adminDictionaryService.createDictionary(entity);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("创建字典失败", e);
            return ApiResult.error("创建字典失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/dictionary/update")
    public ApiResult updateDictionary(@RequestBody DictionaryEntity entity) {
        try {
            adminDictionaryService.updateDictionary(entity);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("更新字典失败", e);
            return ApiResult.error("更新字典失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/dictionary/delete")
    public ApiResult deleteDictionary(@RequestBody Map<String, Object> params) {
        try {
            Integer id = MapUtils.getInteger(params, "id");
            adminDictionaryService.deleteDictionary(id);
            return ApiResult.ok();
        } catch (Exception e) {
            logger.error("删除字典失败", e);
            return ApiResult.error("删除字典失败：" + e.getMessage());
        }
    }
    
    // ==================== 任务管理 ====================
    
    /*@GetMapping("/task/list")
    public ApiResult getTaskList(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageItems,
            @RequestParam(required = false) String appType,
            @RequestParam(required = false) String queryType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long startTime,
            @RequestParam(required = false) Long endTime,
            @RequestParam(required = false) String search) {
        try {
            Map<String, Object> result = adminTaskService.getTaskList(pageNo, pageItems, appType, queryType, status, startTime, endTime, search);
            return ApiResult.ok(result);
        } catch (Exception e) {
            logger.error("获取任务列表失败", e);
            return ApiResult.error("获取任务列表失败：" + e.getMessage());
        }
    }*/
}
