package com.fiberhome.buquery.controller;

import com.fiberhome.buquery.common.ApiResult;
import com.fiberhome.buquery.common.BusinessException;
import com.fiberhome.buquery.entity.ResourceEntity;
import com.fiberhome.buquery.entity.ResourceBusinessEntity;
import com.fiberhome.buquery.entity.ResourceParamEntity;
import com.fiberhome.buquery.service.ResourceService;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 资源控制器
 * 提供资源的增删改查、参数管理和业务关联等接口
 */
@RestController
@RequestMapping("/api/resource")
public class ResourceController {

    private static final Logger logger = LoggerFactory.getLogger(ResourceController.class);

    /** 资源服务 */
    @Autowired
    private ResourceService resourceService;

    /**
     * 获取所有资源列表
     * 
     * @return 资源列表
     */
    @GetMapping("/list")
    public ApiResult getResourceList() {
        try {
            logger.info("查询资源列表");
            List<ResourceEntity> list = resourceService.getAllResources();
            return ApiResult.ok(list);
        } catch (BusinessException e) {
            logger.error("查询资源列表业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("查询资源列表系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }

    /**
     * 获取资源详情（包含参数和业务关联信息）
     * 
     * @param resourceCode 资源编码
     * @return 资源详情
     */
    @GetMapping("/detail")
    public ApiResult getResourceDetail(@RequestParam String resourceCode) {
        try {
            logger.info("查询资源详情，resourceCode={}", resourceCode);
            Map<String, Object> detail = resourceService.getResourceDetail(resourceCode);
            return ApiResult.ok(detail);
        } catch (BusinessException e) {
            logger.error("查询资源详情业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("查询资源详情系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }

    /**
     * 新增资源
     * 
     * @param resource 资源实体
     * @return 新增资源的ID
     */
    @PostMapping("/add")
    public ApiResult addResource(@RequestBody ResourceEntity resource) {
        try {
            logger.info("新增资源请求：{}", resource);
            resource.setCreateTime(System.currentTimeMillis() / 1000);
            Integer resourceId = resourceService.createResource(resource);
            Map<String, Object> result = new HashMap<>();
            result.put("id", resourceId);
            return ApiResult.ok(result);
        } catch (BusinessException e) {
            logger.error("新增资源业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("新增资源系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }

    /**
     * 更新资源
     * 
     * @param resource 资源实体
     * @return 操作结果
     */
    @PostMapping("/update")
    public ApiResult updateResource(@RequestBody ResourceEntity resource) {
        try {
            logger.info("更新资源请求：{}", resource);
            resourceService.updateResource(resource);
            return ApiResult.ok();
        } catch (BusinessException e) {
            logger.error("更新资源业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("更新资源系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }

    /**
     * 删除资源
     * 
     * @param params 包含资源ID的参数
     * @return 操作结果
     */
    @PostMapping("/delete")
    public ApiResult deleteResource(@RequestBody Map<String, Object> params) {
        try {
            Integer id = MapUtils.getInteger(params, "id");
            logger.info("删除资源请求，id={}", id);
            resourceService.deleteResource(id);
            return ApiResult.ok();
        } catch (BusinessException e) {
            logger.error("删除资源业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("删除资源系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }

    /**
     * 获取资源参数列表
     * 
     * @param resourceCode 资源编码
     * @return 资源参数列表
     */
    @GetMapping("/paramList")
    public ApiResult getParamList(@RequestParam String resourceCode) {
        try {
            logger.info("查询资源参数列表，resourceCode={}", resourceCode);
            List<ResourceParamEntity> list = resourceService.getResourceParams(resourceCode);
            return ApiResult.ok(list);
        } catch (BusinessException e) {
            logger.error("查询资源参数列表业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("查询资源参数列表系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }

    /**
     * 获取资源业务关联列表
     * 
     * @param resourceCode 资源编码
     * @return 业务关联列表
     */
    @GetMapping("/businessList")
    public ApiResult getBusinessList(@RequestParam String resourceCode) {
        try {
            logger.info("查询资源业务关联列表，resourceCode={}", resourceCode);
            Map<String, Object> detail = resourceService.getResourceDetail(resourceCode);
            return ApiResult.ok(detail.get("businesses"));
        } catch (BusinessException e) {
            logger.error("查询资源业务关联列表业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("查询资源业务关联列表系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }

    /**
     * 根据业务ID获取资源列表
     * 
     * @param businessId 业务ID
     * @return 资源业务关联列表
     */
    @GetMapping("/listByBusinessId")
    public ApiResult getResourcesByBusinessId(@RequestParam Integer businessId) {
        try {
            logger.info("根据businessId查询资源列表，businessId={}", businessId);
            List<ResourceBusinessEntity> list = resourceService.getResourcesByBusinessId(businessId);
            return ApiResult.ok(list);
        } catch (BusinessException e) {
            logger.error("查询资源列表业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("查询资源列表系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }
}
