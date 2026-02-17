package com.securitytag.mall.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * ========================================
 * 订单商品项VO
 * ========================================
 * 
 * 功能概述：
 * 订单中单个商品项的信息。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class OrderItemVO {

    /**
     * 订单商品ID
     */
    private Long id;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 商品图片
     */
    private String productImage;

    /**
     * 商品单价
     */
    private BigDecimal price;

    /**
     * 购买数量
     */
    private Integer quantity;

    /**
     * 小计金额
     */
    private BigDecimal totalAmount;
}
