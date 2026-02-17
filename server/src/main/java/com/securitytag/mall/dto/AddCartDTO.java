package com.securitytag.mall.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * ========================================
 * 添加购物车请求DTO
 * ========================================
 * 
 * 功能概述：
 * 接收添加商品到购物车的请求参数。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class AddCartDTO {

    /**
     * 商品ID
     */
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    /**
     * 商品数量
     * 最小值为1
     */
    @NotNull(message = "商品数量不能为空")
    @Min(value = 1, message = "商品数量最小为1")
    private Integer quantity;
}
