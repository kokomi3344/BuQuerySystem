package com.fiberhome.buquery.controller;

import com.fiberhome.buquery.common.ApiResult;
import com.fiberhome.buquery.entity.BusinessEntity;
import com.fiberhome.buquery.service.BusinessService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 业务分类控制器
 * 提供业务分类的层级查询接口
 */
@RestController
@RequestMapping("/api/business")
public class BusinessController {
    private static final Logger logger = LoggerFactory.getLogger(BusinessController.class);

    /** 业务服务 */
    @Autowired
    private BusinessService businessService;

    /**
     * 获取一级业务分类列表
     * 
     * @return 一级业务分类列表
     */
    @GetMapping("/firstLevel")
    public ApiResult getFirstLevel() {
        try {
            List<BusinessEntity> list = businessService.getFirstLevel();
            return ApiResult.ok(list);
        } catch (Exception e) {
            logger.error("获取业务一级分类失败", e);
            return ApiResult.error("获取业务一级分类失败: " + e.getMessage());
        }
    }

    /**
     * 根据一级业务分类获取二级业务分类列表
     * 
     * @param businessFirst 一级业务分类名称
     * @return 二级业务分类列表
     */
    @GetMapping("/secondLevel")
    public ApiResult getSecondLevel(@RequestParam(required = false) String businessFirst) {
        try {
            List<BusinessEntity> list = businessService.getSecondLevel(businessFirst);
            return ApiResult.ok(list);
        } catch (Exception e) {
            logger.error("获取业务二级分类失败", e);
            return ApiResult.error("获取业务二级分类失败：" + e.getMessage());
        }
    }

    /**
     * 根据一级和二级业务分类获取三级业务分类列表
     * 
     * @param businessFirst 一级业务分类名称
     * @param businessSecond 二级业务分类名称
     * @return 三级业务分类列表
     */
    @GetMapping("/thirdList")
    public ApiResult getThirdList(@RequestParam String businessFirst, @RequestParam String businessSecond) {
        try {
            List<BusinessEntity> list = businessService.getThirdLevel(businessFirst, businessSecond);
            return ApiResult.ok(list);
        } catch (Exception e) {
            logger.error("获取业务三级分类失败", e);
            return ApiResult.error("获取业务三级分类失败: " + e.getMessage());
        }
    }
}
