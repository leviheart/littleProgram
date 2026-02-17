package com.securitytag.mall.vo;

import lombok.Data;

/**
 * ========================================
 * 登录响应VO
 * ========================================
 * 
 * 功能概述：
 * 登录成功后返回给前端的数据。
 * 包含用户信息和JWT令牌。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class LoginVO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 用户头像URL
     */
    private String avatar;

    /**
     * 手机号（部分隐藏）
     * 如：138****8888
     */
    private String phone;

    /**
     * JWT令牌
     * 前端需要保存此令牌，后续请求需要携带
     */
    private String token;

    /**
     * 令牌过期时间（毫秒时间戳）
     */
    private Long tokenExpire;
}
