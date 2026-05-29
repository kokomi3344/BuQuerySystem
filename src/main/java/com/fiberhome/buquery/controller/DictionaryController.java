package com.fiberhome.buquery.controller;

import com.fiberhome.buquery.common.ApiResult;
import com.fiberhome.buquery.common.BusinessException;
import com.fiberhome.buquery.service.DictionaryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 字典控制器
 * 提供字典数据的查询接口
 */
@RestController
@RequestMapping("/api/dictionary")
public class DictionaryController {

    private static final Logger logger = LoggerFactory.getLogger(DictionaryController.class);

    /** 字典服务 */
    @Autowired
    private DictionaryService dictionaryService;

    /**
     * 查询字典列表
     * 
     * @param type 字典类型（可选）
     * @return 字典列表
     */
    @GetMapping("/list")
    public ApiResult getDictionaryList(@RequestParam(required = false) String type) {
        try {
            logger.info("查询字典列表，type={}", type);
            return ApiResult.ok(dictionaryService.getDictionaryList(type));
        } catch (BusinessException e) {
            logger.error("查询字典列表业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("查询字典列表系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }

    /**
     * 查询单个字典项
     * 
     * @param type 字典类型
     * @param code 字典编码
     * @return 字典项
     */
    @GetMapping("/get")
    public ApiResult getDictionary(@RequestParam String type, @RequestParam String code) {
        try {
            logger.info("查询字典项，type={}, code={}", type, code);
            return ApiResult.ok(dictionaryService.getDictionaryByTypeAndCode(type, code));
        } catch (BusinessException e) {
            logger.error("查询字典项业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("查询字典项系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }
}