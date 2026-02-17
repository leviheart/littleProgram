package com.securitytag.mall.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * ========================================
 * 更新购物车请求DTO
 * ========================================
 * 
 * 功能概述：
 * 接收更新购物车商品数量的请求参数。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class UpdateCartDTO {

    /**
     * 购物车项ID
     */
    @NotNull(message = "购物车项ID不能为空")
    private Long cartId;

    /**
     * 商品数量
     * 最小值为1，如果为0则删除该购物车项
     */
    @NotNull(message = "商品数量不能为空")
    @Min(value = 0, message = "商品数量不能为负数")
    private Integer quantity;
}
