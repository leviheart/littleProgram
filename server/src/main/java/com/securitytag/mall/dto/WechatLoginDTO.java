package com.securitytag.mall.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * ========================================
 * 微信登录请求DTO
 * ========================================
 * 
 * 功能概述：
 * 接收微信小程序登录请求的参数。
 * 
 * 微信登录流程：
 * 1. 小程序调用wx.login()获取code
 * 2. 将code发送到后端
 * 3. 后端用code换取openid和session_key
 * 4. 后端生成JWT令牌返回给前端
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class WechatLoginDTO {

    /**
     * 微信登录临时凭证code
     * 通过wx.login()获取，有效期5分钟
     */
    @NotBlank(message = "登录凭证不能为空")
    private String code;

    /**
     * 用户昵称（可选）
     * 用户授权后从微信获取
     */
    private String nickname;

    /**
     * 用户头像URL（可选）
     * 用户授权后从微信获取
     */
    private String avatar;

    /**
     * 性别（可选）
     * 0：未知
     * 1：男
     * 2：女
     */
    private Integer gender;
}
