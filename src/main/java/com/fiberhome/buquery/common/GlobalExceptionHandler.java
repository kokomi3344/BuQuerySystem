package com.fiberhome.buquery.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * 使用@RestControllerAdvice拦截所有Controller抛出的异常，统一返回ApiResult格式
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 处理业务异常，返回业务错误信息 */
    @ExceptionHandler(BusinessException.class)
    public ApiResult handleBusinessException(BusinessException e) {
        logger.error("业务异常：{}", e.getMessage());
        return ApiResult.error(e.getMessage());
    }

    /** 处理未知异常，返回通用错误信息，避免暴露内部细节 */
    @ExceptionHandler(Exception.class)
    public ApiResult handleException(Exception e) {
        logger.error("系统异常：{}", e.getMessage(), e);
        return ApiResult.error("系统错误");
    }
}
