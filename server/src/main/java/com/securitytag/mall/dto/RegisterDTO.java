package com.securitytag.mall.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * ========================================
 * 用户注册请求DTO
 * ========================================
 * 
 * 功能概述：
 * 接收用户注册请求的参数。
 * 
 * 注册流程：
 * 1. 用户输入手机号，请求发送验证码
 * 2. 用户输入验证码、密码等信息
 * 3. 后端验证验证码，创建用户账号
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class RegisterDTO {

    /**
     * 手机号
     * 必须是11位数字，且唯一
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

    /**
     * 密码
     * 6-20位字符
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20位之间")
    private String password;

    /**
     * 用户昵称（可选）
     * 如果不填，默认使用手机号
     */
    private String nickname;
}
