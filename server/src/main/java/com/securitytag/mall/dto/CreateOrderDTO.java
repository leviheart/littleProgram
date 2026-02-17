package com.securitytag.mall.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * ========================================
 * 创建订单请求DTO
 * ========================================
 * 
 * 功能概述：
 * 接收创建订单的请求参数。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class CreateOrderDTO {

    /**
     * 收货地址ID
     */
    @NotNull(message = "请选择收货地址")
    private Long addressId;

    /**
     * 购物车项ID列表
     * 如果为空，则下单所有选中的购物车商品
     */
    private List<Long> cartIds;

    /**
     * 订单备注
     */
    private String remark;

    /**
     * 支付方式
     * 1：微信支付
     * 2：支付宝支付
     */
    @NotNull(message = "请选择支付方式")
    private Integer payType;
}
