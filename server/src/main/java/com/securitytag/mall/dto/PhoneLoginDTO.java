package com.securitytag.mall.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * ========================================
 * 手机号登录请求DTO
 * ========================================
 * 
 * 功能概述：
 * 接收手机号+验证码登录请求的参数。
 * 
 * 手机号登录流程：
 * 1. 用户输入手机号，请求发送验证码
 * 2. 后端生成验证码并发送短信
 * 3. 用户输入验证码，提交登录
 * 4. 后端验证验证码，生成JWT令牌
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class PhoneLoginDTO {

    /**
     * 手机号
     * 必须是11位数字
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 验证码
     * 6位数字
     */
    @NotBlank(message = "验证码不能为空")
    @Pattern(regexp = "^\\d{6}$", message = "验证码格式不正确")
    private String code;
}
