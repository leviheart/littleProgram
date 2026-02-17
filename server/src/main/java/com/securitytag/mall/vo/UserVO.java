package com.securitytag.mall.vo;

import lombok.Data;

/**
 * ========================================
 * 用户信息VO
 * ========================================
 * 
 * 功能概述：
 * 返回用户详细信息的视图对象。
 * 用于个人中心、用户详情等场景。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class UserVO {

    /**
     * 用户ID
     */
    private Long id;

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
     * 性别
     * 0：未知
     * 1：男
     * 2：女
     */
    private Integer gender;

    /**
     * 生日
     */
    private String birthday;

    /**
     * 注册时间
     */
    private String createTime;
}
