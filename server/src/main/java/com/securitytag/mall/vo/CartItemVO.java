package com.securitytag.mall.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * ========================================
 * 购物车项VO
 * ========================================
 * 
 * 功能概述：
 * 购物车列表中单个商品项的信息。
 * 包含商品信息和购物车信息。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class CartItemVO {

    /**
     * 购物车项ID
     */
    private Long cartId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 商品主图
     */
    private String productImage;

    /**
     * 商品单价
     */
    private BigDecimal price;

    /**
     * 商品数量
     */
    private Integer quantity;

    /**
     * 小计金额
     * = price * quantity
     */
    private BigDecimal subtotal;

    /**
     * 商品库存
     */
    private Integer stock;

    /**
     * 商品状态
     * 0：下架
     * 1：上架
     */
    private Integer productStatus;

    /**
     * 是否选中
     */
    private Integer selected;

    /**
     * 商品单位
     */
    private String unit;
}
