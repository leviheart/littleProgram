package com.securitytag.mall.controller;

import com.securitytag.mall.common.Result;
import com.securitytag.mall.dto.AddressDTO;
import com.securitytag.mall.service.AddressService;
import com.securitytag.mall.vo.AddressVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ========================================
 * 地址控制器
 * ========================================
 * 
 * 功能概述：
 * 处理收货地址相关的HTTP请求。
 * 
 * 接口列表：
 * GET    /api/address/list     - 获取地址列表
 * GET    /api/address/{id}     - 获取地址详情
 * POST   /api/address          - 添加地址
 * PUT    /api/address          - 更新地址
 * DELETE /api/address/{id}     - 删除地址
 * PUT    /api/address/default/{id} - 设置默认地址
 * GET    /api/address/default  - 获取默认地址
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/address")
@Api(tags = "地址模块")
public class AddressController {

    /**
     * 地址服务
     */
    @Autowired
    private AddressService addressService;

    /**
     * 获取地址列表
     * 
     * @param authentication 认证信息
     * @return 地址列表
     */
    @GetMapping("/list")
    @ApiOperation("获取地址列表")
    public Result<List<AddressVO>> getAddressList(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        List<AddressVO> addresses = addressService.getAddressList(userId);
        return Result.success(addresses);
    }

    /**
     * 获取地址详情
     * 
     * @param id             地址ID
     * @param authentication 认证信息
     * @return 地址信息
     */
    @GetMapping("/{id}")
    @ApiOperation("获取地址详情")
    public Result<AddressVO> getAddressById(@PathVariable Long id,
                                            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        AddressVO address = addressService.getAddressById(userId, id);
        return Result.success(address);
    }

    /**
     * 添加地址
     * 
     * @param dto            地址信息
     * @param authentication 认证信息
     * @return 添加结果
     */
    @PostMapping
    @ApiOperation("添加地址")
    public Result<Void> addAddress(@Validated @RequestBody AddressDTO dto,
                                   Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        boolean success = addressService.addAddress(userId, dto);
        return success ? Result.success() : Result.error("添加失败");
    }

    /**
     * 更新地址
     * 
     * @param dto            地址信息
     * @param authentication 认证信息
     * @return 更新结果
     */
    @PutMapping
    @ApiOperation("更新地址")
    public Result<Void> updateAddress(@Validated @RequestBody AddressDTO dto,
                                      Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        boolean success = addressService.updateAddress(userId, dto);
        return success ? Result.success() : Result.error("更新失败");
    }

    /**
     * 删除地址
     * 
     * @param id             地址ID
     * @param authentication 认证信息
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @ApiOperation("删除地址")
    public Result<Void> deleteAddress(@PathVariable Long id,
                                      Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        boolean success = addressService.deleteAddress(userId, id);
        return success ? Result.success() : Result.error("删除失败");
    }

    /**
     * 设置默认地址
     * 
     * @param id             地址ID
     * @param authentication 认证信息
     * @return 设置结果
     */
    @PutMapping("/default/{id}")
    @ApiOperation("设置默认地址")
    public Result<Void> setDefault(@PathVariable Long id,
                                   Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        boolean success = addressService.setDefault(userId, id);
        return success ? Result.success() : Result.error("设置失败");
    }

    /**
     * 获取默认地址
     * 
     * @param authentication 认证信息
     * @return 默认地址
     */
    @GetMapping("/default")
    @ApiOperation("获取默认地址")
    public Result<AddressVO> getDefaultAddress(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        AddressVO address = addressService.getDefaultAddress(userId);
        return Result.success(address);
    }
}
