package com.securitytag.mall.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * ========================================
 * 更新用户信息请求DTO
 * ========================================
 * 
 * 功能概述：
 * 接收更新用户信息的请求参数。
 * 用户可以修改昵称、头像、性别、生日等信息。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class UpdateUserDTO {

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 用户头像URL
     */
    private String avatar;

    /**
     * 性别
     * 0：未知
     * 1：男
     * 2：女
     */
    private Integer gender;

    /**
     * 生日
     * 格式：yyyy-MM-dd
     */
    private String birthday;
}
