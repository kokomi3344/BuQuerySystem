package com.fiberhome.buquery.controller;

import com.fiberhome.buquery.common.ApiResult;
import com.fiberhome.buquery.common.BusinessException;
import com.fiberhome.buquery.service.KeywordResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 关键词资源控制器
 * 提供关键词与资源映射关系的查询接口
 */
@RestController
@RequestMapping("/api/keyword-resource")
public class KeywordResourceController {

    /** 关键词资源服务 */
    @Autowired
    private KeywordResourceService keywordResourceService;

    /**
     * 获取关键词资源映射关系
     * 
     * @return 关键词资源映射Map
     */
    @GetMapping("/map")
    public ApiResult getKeywordResourceMap() {
        try {
            return ApiResult.ok(keywordResourceService.getKeywordResourceMap());
        } catch (BusinessException e) {
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            return ApiResult.error("系统错误");
        }
    }
}
