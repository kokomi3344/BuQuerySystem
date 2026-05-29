package com.fiberhome.buquery.common;

/**
 * 业务异常类
 * 用于封装业务逻辑中出现的异常，会被全局异常处理器捕获并返回给前端
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
