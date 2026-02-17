package com.securitytag.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * ========================================
 * 商品分类实体类
 * ========================================
 * 
 * 功能概述：
 * 对应数据库表t_category，存储商品分类信息。
 * 支持多级分类（通过parent_id实现）。
 * 
 * 数据库表结构：
 * CREATE TABLE t_category (
 *   id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
 *   name VARCHAR(64) NOT NULL COMMENT '分类名称',
 *   parent_id BIGINT DEFAULT 0 COMMENT '父分类ID，0表示顶级分类',
 *   level INT DEFAULT 1 COMMENT '分类层级：1一级 2二级 3三级',
 *   icon VARCHAR(255) COMMENT '分类图标URL',
 *   sort INT DEFAULT 0 COMMENT '排序序号，越小越靠前',
 *   status TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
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
@TableName("t_category")
public class Category extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 分类名称
     * 如：防盗标签、防盗扣、防盗器等
     */
    private String name;

    /**
     * 父分类ID
     * 0：顶级分类
     * 大于0：子分类，值为父分类的ID
     */
    private Long parentId;

    /**
     * 分类层级
     * 1：一级分类（如：防盗标签）
     * 2：二级分类（如：RFID标签、AM标签）
     * 3：三级分类（如：小标签、大标签）
     */
    private Integer level;

    /**
     * 分类图标URL
     * 用于前端展示分类图标
     */
    private String icon;

    /**
     * 排序序号
     * 数值越小越靠前
     * 用于控制前端分类显示顺序
     */
    private Integer sort;

    /**
     * 分类状态
     * 0：禁用（前端不显示）
     * 1：正常
     */
    private Integer status;
}
