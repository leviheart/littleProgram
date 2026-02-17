package com.securitytag.mall.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * ========================================
 * 创建订单结果VO
 * ========================================
 * 
 * 功能概述：
 * 创建订单成功后返回的信息。
 * 包含订单号和支付信息。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class CreateOrderResultVO {

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 实付金额
     */
    private BigDecimal payAmount;

    /**
     * 支付方式
     */
    private Integer payType;

    /**
     * 微信支付参数（微信支付时返回）
     * 前端调用wx.requestPayment使用
     */
    private Object payParams;
}
