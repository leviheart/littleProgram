package com.securitytag.mall.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * ========================================
 * 收货地址请求DTO
 * ========================================
 * 
 * 功能概述：
 * 接收添加/更新收货地址的请求参数。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class AddressDTO {

    /**
     * 地址ID（更新时需要）
     */
    private Long id;

    /**
     * 收货人姓名
     */
    @NotBlank(message = "收货人姓名不能为空")
    private String receiver;

    /**
     * 收货人电话
     */
    @NotBlank(message = "收货人电话不能为空")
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
    @NotBlank(message = "详细地址不能为空")
    private String address;

    /**
     * 是否设为默认地址
     */
    private Integer isDefault;
}
