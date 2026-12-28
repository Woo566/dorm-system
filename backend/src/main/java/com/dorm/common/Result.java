package com.dorm.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回结果类
 * <p>
 * 所有 Controller 接口统一返回该结构，前端通过 code 判断成功与否：
 * 200 表示成功，401/403 表示未认证或无权限，500 表示业务或系统异常。
 *
 * @param <T> 业务数据类型
 */
@Data
public class Result<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer code;
    private String message;
    private T data;

    /**
     * 成功响应（无业务数据）
     */
    public static <T> Result<T> success() {
        return success(null);
    }

    /**
     * 成功响应（携带业务数据）
     *
     * @param data 返回给前端的数据
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }

    /**
     * 成功响应（自定义提示信息 + 业务数据）
     */
    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    /**
     * 失败响应（默认 500 与固定提示）
     */
    public static <T> Result<T> error() {
        return error(500, "操作失败");
    }

    /**
     * 失败响应（自定义提示信息，状态码固定 500）
     */
    public static <T> Result<T> error(String message) {
        return error(500, message);
    }

    /**
     * 失败响应（自定义状态码与提示信息）
     */
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}

