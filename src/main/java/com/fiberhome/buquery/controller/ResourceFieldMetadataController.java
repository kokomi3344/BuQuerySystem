package com.fiberhome.buquery.controller;

import com.fiberhome.buquery.common.ApiResult;
import com.fiberhome.buquery.common.BusinessException;
import com.fiberhome.buquery.entity.ResourceFieldMetadataEntity;
import com.fiberhome.buquery.service.ResourceFieldMetadataService;
import com.fiberhome.buquery.service.ResultService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资源字段元数据控制器
 * 提供字段元数据的查询和更新接口
 */
@RestController
@RequestMapping("/api/metadata")
public class ResourceFieldMetadataController {

    private static final Logger logger = LoggerFactory.getLogger(ResourceFieldMetadataController.class);

    /** 资源字段元数据服务 */
    @Autowired
    private ResourceFieldMetadataService metadataService;

    /** 结果服务 */
    @Autowired
    private ResultService resultService;

    /**
     * 获取字段元数据列表
     * 
     * @param resourceCode 资源编码
     * @return 字段元数据列表
     */
    @GetMapping("/list")
    public ApiResult getMetadataList(@RequestParam String resourceCode) {
        try {
            logger.info("查询字段元数据列表，resourceCode={}", resourceCode);
            List<ResourceFieldMetadataEntity> list = metadataService.getMetadataByResourceCode(resourceCode);
            return ApiResult.ok(list);
        } catch (BusinessException e) {
            logger.error("查询字段元数据列表业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("查询字段元数据列表系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }

    /**
     * 更新字段元数据
     * 
     * @param metadata 字段元数据实体
     * @return 操作结果
     */
    @PostMapping("/update")
    public ApiResult updateMetadata(@RequestBody ResourceFieldMetadataEntity metadata) {
        try {
            logger.info("更新字段元数据请求：{}", metadata);
            metadataService.updateMetadata(metadata);
            return ApiResult.ok();
        } catch (BusinessException e) {
            logger.error("更新字段元数据业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("更新字段元数据系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }

    /**
     * 批量更新字段元数据
     * 
     * @param metadataList 字段元数据实体列表
     * @return 操作结果
     */
    @PostMapping("/batchUpdate")
    public ApiResult batchUpdateMetadata(@RequestBody List<ResourceFieldMetadataEntity> metadataList) {
        try {
            logger.info("批量更新字段元数据请求，数量={}", metadataList.size());
            for (ResourceFieldMetadataEntity metadata : metadataList) {
                metadataService.updateMetadata(metadata);
            }
            return ApiResult.ok();
        } catch (BusinessException e) {
            logger.error("批量更新字段元数据业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("批量更新字段元数据系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }

    /**
     * 获取展示字段列表
     * 只返回标记为展示的字段
     * 
     * @param resourceCode 资源编码
     * @return 展示字段列表
     */
    @GetMapping("/fields")
    public ApiResult getDisplayFields(@RequestParam String resourceCode) {
        try {
            logger.info("查询展示字段列表，resourceCode={}", resourceCode);
            List<ResourceFieldMetadataEntity> list = metadataService.getDisplayMetadataByResourceCode(resourceCode);
            return ApiResult.ok(list);
        } catch (BusinessException e) {
            logger.error("查询展示字段列表业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("查询展示字段列表系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }
}
