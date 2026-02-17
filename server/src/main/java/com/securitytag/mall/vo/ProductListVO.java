package com.securitytag.mall.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * ========================================
 * 商品列表VO
 * ========================================
 * 
 * 功能概述：
 * 商品列表页显示的商品信息。
 * 只包含列表展示所需的字段，减少数据传输。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class ProductListVO {

    /**
     * 商品ID
     */
    private Long id;

    /**
     * 商品名称
     */
    private String name;

    /**
     * 商品副标题
     */
    private String subtitle;

    /**
     * 主图URL
     */
    private String mainImage;

    /**
     * 销售价格
     */
    private BigDecimal price;

    /**
     * 原价（划线价）
     */
    private BigDecimal originalPrice;

    /**
     * 销量
     */
    private Integer sales;

    /**
     * 库存
     */
    private Integer stock;

    /**
     * 单位
     */
    private String unit;

    /**
     * 是否热销
     */
    private Integer isHot;

    /**
     * 是否新品
     */
    private Integer isNew;
}
