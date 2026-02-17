package com.securitytag.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * ========================================
 * 购物车实体类
 * ========================================
 * 
 * 功能概述：
 * 对应数据库表t_cart，存储用户购物车中的商品信息。
 * 每个用户可以添加多个商品到购物车。
 * 
 * 数据库表结构：
 * CREATE TABLE t_cart (
 *   id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '购物车ID',
 *   user_id BIGINT NOT NULL COMMENT '用户ID',
 *   product_id BIGINT NOT NULL COMMENT '商品ID',
 *   quantity INT DEFAULT 1 COMMENT '商品数量',
 *   selected TINYINT DEFAULT 1 COMMENT '是否选中：0否 1是',
 *   create_time DATETIME COMMENT '创建时间',
 *   update_time DATETIME COMMENT '更新时间',
 *   deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
 *   UNIQUE KEY uk_user_product (user_id, product_id)
 * );
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_cart")
public class Cart extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     * 关联t_user表
     */
    private Long userId;

    /**
     * 商品ID
     * 关联t_product表
     */
    private Long productId;

    /**
     * 商品数量
     * 用户添加到购物车的商品数量
     */
    private Integer quantity;

    /**
     * 是否选中
     * 0：未选中（结算时不包含）
     * 1：已选中（结算时包含）
     */
    private Integer selected;
}
