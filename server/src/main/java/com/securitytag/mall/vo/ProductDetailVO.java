package com.securitytag.mall.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * ========================================
 * 商品详情VO
 * ========================================
 * 
 * 功能概述：
 * 商品详情页显示的完整商品信息。
 * 包含商品的所有详细信息。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class ProductDetailVO {

    /**
     * 商品ID
     */
    private Long id;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 分类名称
     */
    private String categoryName;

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
     * 副图URL列表
     */
    private List<String> subImages;

    /**
     * 商品详情（富文本）
     */
    private String detail;

    /**
     * 销售价格
     */
    private BigDecimal price;

    /**
     * 原价（划线价）
     */
    private BigDecimal originalPrice;

    /**
     * 库存
     */
    private Integer stock;

    /**
     * 销量
     */
    private Integer sales;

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

    /**
     * 是否推荐
     */
    private Integer isRecommend;

    /**
     * 商品状态
     * 0：下架
     * 1：上架
     */
    private Integer status;
}
