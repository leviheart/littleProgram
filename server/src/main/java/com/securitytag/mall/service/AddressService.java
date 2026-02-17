package com.securitytag.mall.service;

import com.securitytag.mall.dto.AddressDTO;
import com.securitytag.mall.vo.AddressVO;

import java.util.List;

/**
 * ========================================
 * 地址服务接口
 * ========================================
 * 
 * 功能概述：
 * 定义收货地址相关的业务方法。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
public interface AddressService {

    /**
     * 获取用户地址列表
     * 
     * @param userId 用户ID
     * @return 地址列表
     */
    List<AddressVO> getAddressList(Long userId);

    /**
     * 获取地址详情
     * 
     * @param userId    用户ID
     * @param addressId 地址ID
     * @return 地址信息
     */
    AddressVO getAddressById(Long userId, Long addressId);

    /**
     * 添加收货地址
     * 
     * @param userId 用户ID
     * @param dto    地址信息
     * @return 是否添加成功
     */
    boolean addAddress(Long userId, AddressDTO dto);

    /**
     * 更新收货地址
     * 
     * @param userId 用户ID
     * @param dto    地址信息
     * @return 是否更新成功
     */
    boolean updateAddress(Long userId, AddressDTO dto);

    /**
     * 删除收货地址
     * 
     * @param userId    用户ID
     * @param addressId 地址ID
     * @return 是否删除成功
     */
    boolean deleteAddress(Long userId, Long addressId);

    /**
     * 设置默认地址
     * 
     * @param userId    用户ID
     * @param addressId 地址ID
     * @return 是否设置成功
     */
    boolean setDefault(Long userId, Long addressId);

    /**
     * 获取默认地址
     * 
     * @param userId 用户ID
     * @return 默认地址，如果没有则返回null
     */
    AddressVO getDefaultAddress(Long userId);
}
