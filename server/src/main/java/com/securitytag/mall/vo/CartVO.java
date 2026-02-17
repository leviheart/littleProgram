package com.securitytag.mall.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * ========================================
 * 购物车VO
 * ========================================
 * 
 * 功能概述：
 * 购物车完整信息，包含所有商品项和汇总信息。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class CartVO {

    /**
     * 购物车商品列表
     */
    private List<CartItemVO> items;

    /**
     * 商品总数量
     */
    private Integer totalCount;

    /**
     * 选中商品总数量
     */
    private Integer selectedCount;

    /**
     * 选中商品总金额
     */
    private BigDecimal selectedAmount;

    /**
     * 是否全选
     */
    private Boolean allSelected;
}
