package com.securitytag.mall.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * ========================================
 * 订单VO
 * ========================================
 * 
 * 功能概述：
 * 返回订单信息的视图对象。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class OrderVO {

    /**
     * 订单ID
     */
    private Long id;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 收货人
     */
    private String receiver;

    /**
     * 收货人电话
     */
    private String receiverPhone;

    /**
     * 收货地址
     */
    private String receiverAddress;

    /**
     * 商品总金额
     */
    private BigDecimal totalAmount;

    /**
     * 运费
     */
    private BigDecimal freightAmount;

    /**
     * 实付金额
     */
    private BigDecimal payAmount;

    /**
     * 支付方式
     * 1：微信支付
     * 2：支付宝支付
     */
    private Integer payType;

    /**
     * 支付时间
     */
    private String payTime;

    /**
     * 订单状态
     * 0：待支付
     * 1：待发货
     * 2：待收货
     * 3：已完成
     * 4：已取消
     * 5：已退款
     */
    private Integer status;

    /**
     * 订单状态描述
     */
    private String statusDesc;

    /**
     * 发货时间
     */
    private String deliveryTime;

    /**
     * 收货时间
     */
    private String receiveTime;

    /**
     * 订单备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 订单商品列表
     */
    private List<OrderItemVO> items;
}
