package com.securitytag.mall.common;

import lombok.Data;

import java.io.Serializable;

/**
 * ========================================
 * 统一响应结果封装类
 * ========================================
 * 
 * 功能概述：
 * 所有API接口的返回结果都使用此类进行统一封装，
 * 保证前端接收到的数据格式一致，便于统一处理。
 * 
 * 响应格式：
 * {
 *   "code": 200,           // 状态码：200成功，其他为失败
 *   "message": "操作成功",  // 提示信息
 *   "data": {}             // 返回的数据（可为任意类型）
 * }
 * 
 * 使用示例：
 * // 成功响应（无数据）
 * return Result.success();
 * 
 * // 成功响应（有数据）
 * return Result.success(user);
 * 
 * // 失败响应
 * return Result.error("用户名已存在");
 * 
 * @param <T> 返回数据的类型
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态码
     * 200：成功
     * 400：参数错误
     * 401：未授权
     * 403：禁止访问
     * 404：资源不存在
     * 500：服务器内部错误
     */
    private Integer code;

    /**
     * 提示信息
     * 成功时返回"操作成功"
     * 失败时返回具体的错误原因
     */
    private String message;

    /**
     * 返回的数据
     * 可以是任意类型：对象、列表、基本类型等
     */
    private T data;

    /**
     * 时间戳（可选，用于防止缓存）
     */
    private Long timestamp;

    /**
     * 默认构造函数
     * 自动设置当前时间戳
     */
    public Result() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 全参构造函数
     * 
     * @param code    状态码
     * @param message 提示信息
     * @param data    返回数据
     */
    public Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 成功响应（无数据）
     * 
     * @param <T> 数据类型
     * @return Result对象，code=200，message="操作成功"
     */
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    /**
     * 成功响应（有数据）
     * 
     * @param data 返回的数据
     * @param <T>  数据类型
     * @return Result对象，code=200，message="操作成功"
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /**
     * 成功响应（自定义消息）
     * 
     * @param message 提示信息
     * @param data    返回的数据
     * @param <T>     数据类型
     * @return Result对象，code=200
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    /**
     * 失败响应（默认错误信息）
     * 
     * @param <T> 数据类型
     * @return Result对象，code=500，message="操作失败"
     */
    public static <T> Result<T> error() {
        return new Result<>(500, "操作失败", null);
    }

    /**
     * 失败响应（自定义错误信息）
     * 
     * @param message 错误信息
     * @param <T>     数据类型
     * @return Result对象，code=500
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /**
     * 失败响应（自定义状态码和错误信息）
     * 
     * @param code    状态码
     * @param message 错误信息
     * @param <T>     数据类型
     * @return Result对象
     */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }

    /**
     * 参数错误响应
     * 
     * @param message 错误信息
     * @param <T>     数据类型
     * @return Result对象，code=400
     */
    public static <T> Result<T> badRequest(String message) {
        return new Result<>(400, message, null);
    }

    /**
     * 未授权响应
     * 
     * @param <T> 数据类型
     * @return Result对象，code=401
     */
    public static <T> Result<T> unauthorized() {
        return new Result<>(401, "未授权，请先登录", null);
    }

    /**
     * 未授权响应（自定义消息）
     * 
     * @param message 错误信息
     * @param <T>     数据类型
     * @return Result对象，code=401
     */
    public static <T> Result<T> unauthorized(String message) {
        return new Result<>(401, message, null);
    }

    /**
     * 禁止访问响应
     * 
     * @param <T> 数据类型
     * @return Result对象，code=403
     */
    public static <T> Result<T> forbidden() {
        return new Result<>(403, "禁止访问", null);
    }

    /**
     * 资源不存在响应
     * 
     * @param message 错误信息
     * @param <T>     数据类型
     * @return Result对象，code=404
     */
    public static <T> Result<T> notFound(String message) {
        return new Result<>(404, message, null);
    }
}
