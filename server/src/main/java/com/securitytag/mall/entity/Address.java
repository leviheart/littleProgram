package com.securitytag.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * ========================================
 * 收货地址实体类
 * ========================================
 * 
 * 功能概述：
 * 对应数据库表t_address，存储用户的收货地址信息。
 * 每个用户可以有多个收货地址，但只能有一个默认地址。
 * 
 * 数据库表结构：
 * CREATE TABLE t_address (
 *   id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '地址ID',
 *   user_id BIGINT NOT NULL COMMENT '用户ID',
 *   receiver VARCHAR(64) NOT NULL COMMENT '收货人姓名',
 *   phone VARCHAR(11) NOT NULL COMMENT '收货人电话',
 *   province VARCHAR(32) COMMENT '省份',
 *   city VARCHAR(32) COMMENT '城市',
 *   district VARCHAR(32) COMMENT '区/县',
 *   address VARCHAR(255) NOT NULL COMMENT '详细地址',
 *   is_default TINYINT DEFAULT 0 COMMENT '是否默认：0否 1是',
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
@TableName("t_address")
public class Address extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     * 关联t_user表
     */
    private Long userId;

    /**
     * 收货人姓名
     */
    private String receiver;

    /**
     * 收货人电话
     * 用于配送员联系收货人
     */
    private String phone;

    /**
     * 省份
     * 如：广东省
     */
    private String province;

    /**
     * 城市
     * 如：深圳市
     */
    private String city;

    /**
     * 区/县
     * 如：南山区
     */
    private String district;

    /**
     * 详细地址
     * 具体到门牌号
     */
    private String address;

    /**
     * 是否默认地址
     * 0：否
     * 1：是（下单时默认选择此地址）
     */
    private Integer isDefault;
}
