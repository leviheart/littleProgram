package com.securitytag.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * ========================================
 * 用户实体类
 * ========================================
 * 
 * 功能概述：
 * 对应数据库表t_user，存储用户基本信息。
 * 支持微信小程序登录和手机号登录两种方式。
 * 
 * 数据库表结构：
 * CREATE TABLE t_user (
 *   id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
 *   openid VARCHAR(64) COMMENT '微信openid',
 *   union_id VARCHAR(64) COMMENT '微信unionid',
 *   nickname VARCHAR(64) COMMENT '用户昵称',
 *   avatar VARCHAR(255) COMMENT '用户头像URL',
 *   phone VARCHAR(11) COMMENT '手机号',
 *   password VARCHAR(128) COMMENT '密码（加密存储）',
 *   gender TINYINT DEFAULT 0 COMMENT '性别：0未知 1男 2女',
 *   birthday DATE COMMENT '生日',
 *   status TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
 *   last_login_time DATETIME COMMENT '最后登录时间',
 *   last_login_ip VARCHAR(64) COMMENT '最后登录IP',
 *   create_time DATETIME COMMENT '创建时间',
 *   update_time DATETIME COMMENT '更新时间',
 *   deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
 * );
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_user")
public class User extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 微信小程序openid
     * 用户微信登录的唯一标识
     * 用于微信授权登录
     */
    private String openid;

    /**
     * 微信unionid
     * 同一用户在同一开放平台下的唯一标识
     * 用于多应用联合登录
     */
    private String unionId;

    /**
     * 用户昵称
     * 可以来自微信昵称或用户自定义
     */
    private String nickname;

    /**
     * 用户头像URL
     * 存储头像图片的访问地址
     */
    private String avatar;

    /**
     * 手机号
     * 用于手机号登录和接收验证码
     * 需要唯一
     */
    private String phone;

    /**
     * 密码
     * 使用BCrypt加密存储
     * 手机号登录时需要验证
     */
    private String password;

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

    /**
     * 账号状态
     * 0：禁用（无法登录）
     * 1：正常
     */
    private Integer status;

    /**
     * 最后登录时间
     * 每次登录成功后更新
     */
    private String lastLoginTime;

    /**
     * 最后登录IP
     * 用于安全审计
     */
    private String lastLoginIp;
}
