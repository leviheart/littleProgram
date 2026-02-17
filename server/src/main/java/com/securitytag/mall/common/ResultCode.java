package com.securitytag.mall.common;

/**
 * ========================================
 * 系统状态码枚举类
 * ========================================
 * 
 * 功能概述：
 * 定义系统中所有可能的状态码，统一管理错误码和对应的描述信息。
 * 便于维护和扩展，避免在代码中使用魔法数字。
 * 
 * 使用示例：
 * Result.error(ResultCode.USER_NOT_EXIST.getCode(), ResultCode.USER_NOT_EXIST.getMessage())
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
public enum ResultCode {

    // ========================================
    // 成功状态码（2xx）
    // ========================================
    SUCCESS(200, "操作成功"),
    CREATED(201, "创建成功"),
    UPDATED(202, "更新成功"),
    DELETED(203, "删除成功"),

    // ========================================
    // 客户端错误（4xx）
    // ========================================
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权，请先登录"),
    TOKEN_EXPIRED(401, "登录已过期，请重新登录"),
    TOKEN_INVALID(401, "无效的登录凭证"),
    FORBIDDEN(403, "禁止访问，权限不足"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    PARAM_ERROR(400, "参数校验失败"),

    // ========================================
    // 用户相关错误（1xxx）
    // ========================================
    USER_NOT_EXIST(1001, "用户不存在"),
    USER_ALREADY_EXIST(1002, "用户名已存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    PHONE_ALREADY_BIND(1004, "手机号已被绑定"),
    ACCOUNT_DISABLED(1005, "账号已被禁用"),
    VERIFY_CODE_ERROR(1006, "验证码错误"),
    VERIFY_CODE_EXPIRED(1007, "验证码已过期"),
    OLD_PASSWORD_ERROR(1008, "原密码错误"),
    WECHAT_LOGIN_ERROR(1009, "微信登录失败"),

    // ========================================
    // 商品相关错误（2xxx）
    // ========================================
    PRODUCT_NOT_EXIST(2001, "商品不存在"),
    PRODUCT_OFF_SHELF(2002, "商品已下架"),
    PRODUCT_STOCK_NOT_ENOUGH(2003, "商品库存不足"),
    CATEGORY_NOT_EXIST(2004, "商品分类不存在"),
    SKU_NOT_EXIST(2005, "商品规格不存在"),

    // ========================================
    // 订单相关错误（3xxx）
    // ========================================
    ORDER_NOT_EXIST(3001, "订单不存在"),
    ORDER_STATUS_ERROR(3002, "订单状态异常"),
    ORDER_ALREADY_PAID(3003, "订单已支付"),
    ORDER_ALREADY_CANCELLED(3004, "订单已取消"),
    ORDER_CANNOT_CANCEL(3005, "当前订单状态不允许取消"),
    ORDER_CANNOT_PAY(3006, "当前订单状态不允许支付"),
    ORDER_CANNOT_DELIVER(3007, "当前订单状态不允许发货"),
    ORDER_CANNOT_RECEIVE(3008, "当前订单状态不允许确认收货"),

    // ========================================
    // 购物车相关错误（4xxx）
    // ========================================
    CART_ITEM_NOT_EXIST(4001, "购物车商品不存在"),
    CART_ITEM_ALREADY_EXIST(4002, "商品已在购物车中"),

    // ========================================
    // 地址相关错误（5xxx）
    // ========================================
    ADDRESS_NOT_EXIST(5001, "收货地址不存在"),
    ADDRESS_LIMIT_EXCEEDED(5002, "收货地址数量已达上限"),

    // ========================================
    // 支付相关错误（6xxx）
    // ========================================
    PAY_ERROR(6001, "支付失败"),
    PAY_TIMEOUT(6002, "支付超时"),
    REFUND_ERROR(6003, "退款失败"),

    // ========================================
    // 文件上传相关错误（7xxx）
    // ========================================
    FILE_UPLOAD_ERROR(7001, "文件上传失败"),
    FILE_TYPE_NOT_ALLOWED(7002, "文件类型不允许"),
    FILE_SIZE_EXCEEDED(7003, "文件大小超出限制"),

    // ========================================
    // 服务器错误（5xx）
    // ========================================
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),
    DATABASE_ERROR(501, "数据库操作失败"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用");

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 状态描述
     */
    private final String message;

    /**
     * 构造函数
     * 
     * @param code    状态码
     * @param message 状态描述
     */
    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 获取状态码
     * 
     * @return 状态码
     */
    public Integer getCode() {
        return code;
    }

    /**
     * 获取状态描述
     * 
     * @return 状态描述
     */
    public String getMessage() {
        return message;
    }
}
