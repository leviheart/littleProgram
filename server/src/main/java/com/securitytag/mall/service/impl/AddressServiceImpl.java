package com.securitytag.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.securitytag.mall.common.ResultCode;
import com.securitytag.mall.dto.AddressDTO;
import com.securitytag.mall.entity.Address;
import com.securitytag.mall.exception.BusinessException;
import com.securitytag.mall.mapper.AddressMapper;
import com.securitytag.mall.service.AddressService;
import com.securitytag.mall.vo.AddressVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * ========================================
 * 地址服务实现类
 * ========================================
 * 
 * 功能概述：
 * 实现收货地址相关的业务逻辑。
 * 
 * 业务规则：
 * 1. 每个用户最多可以有20个地址
 * 2. 设置默认地址时，需要取消其他地址的默认状态
 * 3. 删除默认地址后，自动设置第一个地址为默认
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Slf4j
@Service
public class AddressServiceImpl implements AddressService {

    /**
     * 地址数据访问
     */
    @Autowired
    private AddressMapper addressMapper;

    /**
     * 地址数量上限
     */
    private static final int ADDRESS_LIMIT = 20;

    /**
     * 获取用户地址列表
     * 
     * @param userId 用户ID
     * @return 地址列表
     */
    @Override
    public List<AddressVO> getAddressList(Long userId) {
        log.info("获取用户地址列表，userId={}", userId);

        LambdaQueryWrapper<Address> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Address::getUserId, userId)
                .orderByDesc(Address::getIsDefault)
                .orderByDesc(Address::getCreateTime);
        
        List<Address> addresses = addressMapper.selectList(queryWrapper);
        return addresses.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 获取地址详情
     * 
     * @param userId    用户ID
     * @param addressId 地址ID
     * @return 地址信息
     */
    @Override
    public AddressVO getAddressById(Long userId, Long addressId) {
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ADDRESS_NOT_EXIST);
        }
        return convertToVO(address);
    }

    /**
     * 添加收货地址
     * 
     * @param userId 用户ID
     * @param dto    地址信息
     * @return 是否添加成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addAddress(Long userId, AddressDTO dto) {
        log.info("添加收货地址，userId={}", userId);

        // 检查地址数量是否达到上限
        LambdaQueryWrapper<Address> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(Address::getUserId, userId);
        if (addressMapper.selectCount(countWrapper) >= ADDRESS_LIMIT) {
            throw new BusinessException(ResultCode.ADDRESS_LIMIT_EXCEEDED);
        }

        // 创建地址实体
        Address address = new Address();
        BeanUtils.copyProperties(dto, address);
        address.setUserId(userId);

        // 如果是第一个地址或设置为默认，则设为默认地址
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            // 取消其他地址的默认状态
            cancelOtherDefault(userId, null);
            address.setIsDefault(1);
        } else {
            address.setIsDefault(0);
        }

        return addressMapper.insert(address) > 0;
    }

    /**
     * 更新收货地址
     * 
     * @param userId 用户ID
     * @param dto    地址信息
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAddress(Long userId, AddressDTO dto) {
        log.info("更新收货地址，userId={}, addressId={}", userId, dto.getId());

        // 检查地址是否存在且属于当前用户
        Address address = addressMapper.selectById(dto.getId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ADDRESS_NOT_EXIST);
        }

        // 更新地址信息
        BeanUtils.copyProperties(dto, address);

        // 如果设置为默认地址
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            cancelOtherDefault(userId, dto.getId());
        }

        return addressMapper.updateById(address) > 0;
    }

    /**
     * 删除收货地址
     * 
     * @param userId    用户ID
     * @param addressId 地址ID
     * @return 是否删除成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteAddress(Long userId, Long addressId) {
        log.info("删除收货地址，userId={}, addressId={}", userId, addressId);

        // 检查地址是否存在且属于当前用户
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ADDRESS_NOT_EXIST);
        }

        // 删除地址
        int result = addressMapper.deleteById(addressId);

        // 如果删除的是默认地址，则设置第一个地址为默认
        if (result > 0 && address.getIsDefault() == 1) {
            setFirstAsDefault(userId);
        }

        return result > 0;
    }

    /**
     * 设置默认地址
     * 
     * @param userId    用户ID
     * @param addressId 地址ID
     * @return 是否设置成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setDefault(Long userId, Long addressId) {
        log.info("设置默认地址，userId={}, addressId={}", userId, addressId);

        // 检查地址是否存在且属于当前用户
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ADDRESS_NOT_EXIST);
        }

        // 取消其他地址的默认状态
        cancelOtherDefault(userId, addressId);

        // 设置当前地址为默认
        LambdaUpdateWrapper<Address> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Address::getId, addressId)
                .set(Address::getIsDefault, 1);
        return addressMapper.update(null, updateWrapper) > 0;
    }

    /**
     * 获取默认地址
     * 
     * @param userId 用户ID
     * @return 默认地址
     */
    @Override
    public AddressVO getDefaultAddress(Long userId) {
        LambdaQueryWrapper<Address> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Address::getUserId, userId)
                .eq(Address::getIsDefault, 1);
        Address address = addressMapper.selectOne(queryWrapper);
        return address != null ? convertToVO(address) : null;
    }

    /**
     * 取消其他地址的默认状态
     * 
     * @param userId       用户ID
     * @param excludeId    排除的地址ID
     */
    private void cancelOtherDefault(Long userId, Long excludeId) {
        LambdaUpdateWrapper<Address> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Address::getUserId, userId)
                .set(Address::getIsDefault, 0);
        if (excludeId != null) {
            updateWrapper.ne(Address::getId, excludeId);
        }
        addressMapper.update(null, updateWrapper);
    }

    /**
     * 设置第一个地址为默认地址
     * 
     * @param userId 用户ID
     */
    private void setFirstAsDefault(Long userId) {
        LambdaQueryWrapper<Address> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Address::getUserId, userId)
                .orderByDesc(Address::getCreateTime)
                .last("LIMIT 1");
        Address firstAddress = addressMapper.selectOne(queryWrapper);
        
        if (firstAddress != null) {
            LambdaUpdateWrapper<Address> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Address::getId, firstAddress.getId())
                    .set(Address::getIsDefault, 1);
            addressMapper.update(null, updateWrapper);
        }
    }

    /**
     * 将地址实体转换为VO
     * 
     * @param address 地址实体
     * @return 地址VO
     */
    private AddressVO convertToVO(Address address) {
        AddressVO vo = new AddressVO();
        BeanUtils.copyProperties(address, vo);
        
        // 构建完整地址
        StringBuilder fullAddress = new StringBuilder();
        if (address.getProvince() != null) {
            fullAddress.append(address.getProvince());
        }
        if (address.getCity() != null) {
            fullAddress.append(address.getCity());
        }
        if (address.getDistrict() != null) {
            fullAddress.append(address.getDistrict());
        }
        fullAddress.append(address.getAddress());
        vo.setFullAddress(fullAddress.toString());
        
        return vo;
    }
}
