package com.fiberhome.buquery.common;

/**
 * 统一API响应结果封装
 * 用于包装所有Controller返回的数据，提供统一的响应格式
 */
public class ApiResult {
    /** 响应状态码：200表示成功，500表示失败 */
    private int code;
    /** 响应消息 */
    private String message;
    /** 响应数据 */
    private Object data;

    private ApiResult(int code, String message, Object data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /** 返回成功响应，无数据 */
    public static ApiResult ok() {
        return new ApiResult(200, "success", null);
    }

    /** 返回成功响应，携带数据 */
    public static ApiResult ok(Object data) {
        return new ApiResult(200, "success", data);
    }

    /** 返回失败响应，默认500状态码 */
    public static ApiResult error(String message) {
        return new ApiResult(500, message, null);
    }

    /** 返回失败响应，自定义状态码 */
    public static ApiResult error(int code, String message) {
        return new ApiResult(code, message, null);
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public Object getData() {
        return data;
    }
}
