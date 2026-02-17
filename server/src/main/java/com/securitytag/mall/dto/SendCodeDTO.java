package com.securitytag.mall.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * ========================================
 * 发送验证码请求DTO
 * ========================================
 * 
 * 功能概述：
 * 接收发送短信验证码请求的参数。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class SendCodeDTO {

    /**
     * 手机号
     * 必须是11位数字
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 验证码类型
     * login：登录
     * register：注册
     * reset：重置密码
     * 默认为login
     */
    private String type = "login";
}
