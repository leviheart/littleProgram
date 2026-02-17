package com.securitytag.mall.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * ========================================
 * 收货地址VO
 * ========================================
 * 
 * 功能概述：
 * 返回收货地址信息的视图对象。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class AddressVO {

    /**
     * 地址ID
     */
    private Long id;

    /**
     * 收货人姓名
     */
    private String receiver;

    /**
     * 收货人电话
     */
    private String phone;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 区/县
     */
    private String district;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 完整地址
     * 省份+城市+区县+详细地址
     */
    private String fullAddress;

    /**
     * 是否默认地址
     */
    private Integer isDefault;
}
