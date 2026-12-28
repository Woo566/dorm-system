package com.dorm.exception;

import com.dorm.common.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * <p>
 * 捕获 Controller 抛出的异常并转换为统一的 Result 结构返回，
 * 避免异常堆栈直接暴露给前端；业务层通过抛 RuntimeException 传递提示信息。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理所有未分类异常
     *
     * @return 状态码 500，message 为异常信息
     */
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        e.printStackTrace();
        return Result.error(e.getMessage());
    }

    /**
     * 处理运行时异常（业务校验失败主要走这里）
     */
    @ExceptionHandler(RuntimeException.class)
    public Result<String> handleRuntimeException(RuntimeException e) {
        e.printStackTrace();
        return Result.error(e.getMessage());
    }
}

