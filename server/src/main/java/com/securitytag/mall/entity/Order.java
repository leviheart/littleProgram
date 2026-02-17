package com.securitytag.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * ========================================
 * 订单实体类
 * ========================================
 * 
 * 功能概述：
 * 对应数据库表t_order，存储订单基本信息。
 * 订单商品信息存储在t_order_item表中。
 * 
 * 订单状态流转：
 * 待支付(0) -> 待发货(1) -> 待收货(2) -> 已完成(3)
 *         \-> 已取消(4)
 *         \-> 已退款(5)
 * 
 * 数据库表结构：
 * CREATE TABLE t_order (
 *   id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
 *   order_no VARCHAR(64) NOT NULL COMMENT '订单编号',
 *   user_id BIGINT NOT NULL COMMENT '用户ID',
 *   address_id BIGINT COMMENT '收货地址ID',
 *   receiver VARCHAR(64) COMMENT '收货人',
 *   receiver_phone VARCHAR(11) COMMENT '收货人电话',
 *   receiver_address VARCHAR(255) COMMENT '收货地址',
 *   total_amount DECIMAL(10,2) COMMENT '商品总金额',
 *   freight_amount DECIMAL(10,2) DEFAULT 0 COMMENT '运费',
 *   pay_amount DECIMAL(10,2) COMMENT '实付金额',
 *   pay_type TINYINT COMMENT '支付方式：1微信 2支付宝',
 *   pay_time DATETIME COMMENT '支付时间',
 *   status TINYINT DEFAULT 0 COMMENT '订单状态',
 *   delivery_time DATETIME COMMENT '发货时间',
 *   receive_time DATETIME COMMENT '收货时间',
 *   remark VARCHAR(255) COMMENT '订单备注',
 *   create_time DATETIME COMMENT '创建时间',
 *   update_time DATETIME COMMENT '更新时间',
 *   deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
 * );
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_order")
public class Order extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 订单编号
     * 格式：年月日时分秒+4位随机数
     * 如：202401011200001234
     */
    private String orderNo;

    /**
     * 用户ID
     * 关联t_user表
     */
    private Long userId;

    /**
     * 收货地址ID
     * 关联t_address表
     * 下单时记录地址快照
     */
    private Long addressId;

    /**
     * 收货人姓名
     * 下单时从地址复制
     */
    private String receiver;

    /**
     * 收货人电话
     * 下单时从地址复制
     */
    private String receiverPhone;

    /**
     * 收货地址
     * 下单时从地址复制（完整地址）
     */
    private String receiverAddress;

    /**
     * 商品总金额
     * 所有商品价格*数量的总和
     */
    private BigDecimal totalAmount;

    /**
     * 运费
     * 默认为0，可根据规则计算
     */
    private BigDecimal freightAmount;

    /**
     * 实付金额
     * = 商品总金额 + 运费 - 优惠金额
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
     * 支付成功后记录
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
     * 发货时间
     * 商家发货后记录
     */
    private String deliveryTime;

    /**
     * 收货时间
     * 用户确认收货后记录
     */
    private String receiveTime;

    /**
     * 订单备注
     * 用户下单时填写
     */
    private String remark;
}
