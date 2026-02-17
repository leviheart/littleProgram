package com.securitytag.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * ========================================
 * 订单商品实体类
 * ========================================
 * 
 * 功能概述：
 * 对应数据库表t_order_item，存储订单中的商品信息。
 * 一个订单可以包含多个商品项。
 * 
 * 数据库表结构：
 * CREATE TABLE t_order_item (
 *   id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单商品ID',
 *   order_id BIGINT NOT NULL COMMENT '订单ID',
 *   order_no VARCHAR(64) NOT NULL COMMENT '订单编号',
 *   product_id BIGINT NOT NULL COMMENT '商品ID',
 *   product_name VARCHAR(128) COMMENT '商品名称',
 *   product_image VARCHAR(255) COMMENT '商品图片',
 *   price DECIMAL(10,2) COMMENT '商品单价',
 *   quantity INT COMMENT '购买数量',
 *   total_amount DECIMAL(10,2) COMMENT '小计金额',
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
@TableName("t_order_item")
public class OrderItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     * 关联t_order表
     */
    private Long orderId;

    /**
     * 订单编号
     * 冗余存储，便于查询
     */
    private String orderNo;

    /**
     * 商品ID
     * 关联t_product表
     */
    private Long productId;

    /**
     * 商品名称
     * 下单时从商品复制（防止商品改名影响历史订单）
     */
    private String productName;

    /**
     * 商品图片
     * 下单时从商品复制
     */
    private String productImage;

    /**
     * 商品单价
     * 下单时的商品价格（防止商品改价影响历史订单）
     */
    private BigDecimal price;

    /**
     * 购买数量
     */
    private Integer quantity;

    /**
     * 小计金额
     * = 单价 * 数量
     */
    private BigDecimal totalAmount;
}
