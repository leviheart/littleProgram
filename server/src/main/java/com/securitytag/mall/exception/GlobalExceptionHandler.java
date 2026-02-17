package com.securitytag.mall.exception;

import com.securitytag.mall.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.stream.Collectors;

/**
 * ========================================
 * 全局异常处理器
 * ========================================
 * 
 * 功能概述：
 * 统一处理Controller层抛出的各种异常，
 * 将异常转换为统一的响应格式返回给前端。
 * 
 * 处理的异常类型：
 * 1. BusinessException：业务异常，返回业务错误码和消息
 * 2. MethodArgumentNotValidException：参数校验异常（@RequestBody）
 * 3. BindException：参数绑定异常（@ModelAttribute）
 * 4. ConstraintViolationException：参数校验异常（@RequestParam）
 * 5. Exception：其他未知异常，返回500错误
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常
     * 
     * 业务异常是可预期的异常，直接返回异常中的错误码和消息
     * 
     * @param e 业务异常
     * @return 统一响应结果
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        // 记录业务异常日志（warn级别，因为业务异常通常不需要告警）
        log.warn("业务异常：code={}, message={}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理参数校验异常（@RequestBody参数）
     * 
     * 当使用@Valid或@Validated注解校验@RequestBody参数时，
     * 如果校验失败会抛出此异常
     * 
     * @param e 参数校验异常
     * @return 统一响应结果
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        // 获取第一个字段错误
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError != null ? fieldError.getDefaultMessage() : "参数校验失败";
        
        log.warn("参数校验异常：field={}, message={}", 
                fieldError != null ? fieldError.getField() : "unknown", message);
        
        return Result.badRequest(message);
    }

    /**
     * 处理参数绑定异常（@ModelAttribute参数）
     * 
     * 当使用@Valid或@Validated注解校验@ModelAttribute参数时，
     * 如果校验失败会抛出此异常
     * 
     * @param e 参数绑定异常
     * @return 统一响应结果
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e) {
        // 获取第一个字段错误
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError != null ? fieldError.getDefaultMessage() : "参数绑定失败";
        
        log.warn("参数绑定异常：field={}, message={}", 
                fieldError != null ? fieldError.getField() : "unknown", message);
        
        return Result.badRequest(message);
    }

    /**
     * 处理参数校验异常（@RequestParam参数）
     * 
     * 当使用@Validated注解校验@RequestParam参数时，
     * 如果校验失败会抛出此异常
     * 
     * @param e 约束违反异常
     * @return 统一响应结果
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraintViolationException(ConstraintViolationException e) {
        // 获取所有违反约束的消息，用逗号连接
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
        
        log.warn("约束违反异常：message={}", message);
        
        return Result.badRequest(message);
    }

    /**
     * 处理非法参数异常
     * 
     * 当方法接收到非法或不适当的参数时抛出
     * 
     * @param e 非法参数异常
     * @return 统一响应结果
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Void> handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("非法参数异常：message={}", e.getMessage());
        return Result.badRequest(e.getMessage());
    }

    /**
     * 处理空指针异常
     * 
     * 通常是代码bug导致的，需要记录详细日志便于排查
     * 
     * @param e 空指针异常
     * @return 统一响应结果
     */
    @ExceptionHandler(NullPointerException.class)
    public Result<Void> handleNullPointerException(NullPointerException e) {
        // 记录错误日志，包含堆栈信息
        log.error("空指针异常", e);
        return Result.error("系统内部错误，请联系管理员");
    }

    /**
     * 处理其他未知异常
     * 
     * 兜底处理，捕获所有未被其他处理器处理的异常
     * 
     * @param e 异常
     * @return 统一响应结果
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        // 记录错误日志，包含堆栈信息
        log.error("未知异常", e);
        return Result.error("系统繁忙，请稍后重试");
    }
}
