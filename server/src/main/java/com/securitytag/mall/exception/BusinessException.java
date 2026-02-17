package com.securitytag.mall.exception;

import com.securitytag.mall.common.ResultCode;
import lombok.Getter;

/**
 * ========================================
 * 业务异常类
 * ========================================
 * 
 * 功能概述：
 * 自定义业务异常，用于在业务逻辑中抛出可预期的异常。
 * 与系统异常区分，便于统一处理和返回友好的错误信息。
 * 
 * 使用示例：
 * // 抛出带错误码的异常
 * throw new BusinessException(ResultCode.USER_NOT_EXIST);
 * 
 * // 抛出自定义消息的异常
 * throw new BusinessException("用户名不能为空");
 * 
 * // 抛出带错误码和自定义消息的异常
 * throw new BusinessException(ResultCode.PARAM_ERROR, "用户名格式不正确");
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Getter
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 错误码
     * 默认为500（服务器内部错误）
     */
    private final Integer code;

    /**
     * 错误信息
     */
    private final String message;

    /**
     * 构造函数：使用错误码枚举
     * 
     * @param resultCode 错误码枚举
     */
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
        this.message = resultCode.getMessage();
    }

    /**
     * 构造函数：使用自定义错误信息
     * 错误码默认为500
     * 
     * @param message 错误信息
     */
    public BusinessException(String message) {
        super(message);
        this.code = 500;
        this.message = message;
    }

    /**
     * 构造函数：使用错误码枚举和自定义错误信息
     * 
     * @param resultCode 错误码枚举
     * @param message    自定义错误信息
     */
    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
        this.message = message;
    }

    /**
     * 构造函数：使用错误码和错误信息
     * 
     * @param code    错误码
     * @param message 错误信息
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    /**
     * 构造函数：使用错误码枚举和原因异常
     * 
     * @param resultCode 错误码枚举
     * @param cause      原因异常
     */
    public BusinessException(ResultCode resultCode, Throwable cause) {
        super(resultCode.getMessage(), cause);
        this.code = resultCode.getCode();
        this.message = resultCode.getMessage();
    }

    /**
     * 构造函数：使用自定义错误信息和原因异常
     * 
     * @param message 错误信息
     * @param cause   原因异常
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.code = 500;
        this.message = message;
    }
}
