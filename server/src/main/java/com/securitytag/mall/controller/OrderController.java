package com.securitytag.mall.controller;

import com.securitytag.mall.common.PageResult;
import com.securitytag.mall.common.Result;
import com.securitytag.mall.dto.CreateOrderDTO;
import com.securitytag.mall.service.OrderService;
import com.securitytag.mall.vo.CreateOrderResultVO;
import com.securitytag.mall.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * ========================================
 * 订单控制器
 * ========================================
 * 
 * 功能概述：
 * 处理订单相关的HTTP请求。
 * 
 * 接口列表：
 * POST   /api/order/create     - 创建订单
 * POST   /api/order/cancel/{id} - 取消订单
 * POST   /api/order/pay/{id}   - 支付订单
 * POST   /api/order/receive/{id} - 确认收货
 * GET    /api/order/detail/{id} - 订单详情
 * GET    /api/order/list       - 订单列表
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/order")
@Api(tags = "订单模块")
public class OrderController {

    /**
     * 订单服务
     */
    @Autowired
    private OrderService orderService;

    /**
     * 创建订单
     * 
     * @param dto            创建订单请求
     * @param authentication 认证信息
     * @return 创建结果
     */
    @PostMapping("/create")
    @ApiOperation("创建订单")
    public Result<CreateOrderResultVO> createOrder(@Validated @RequestBody CreateOrderDTO dto,
                                                   Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        CreateOrderResultVO result = orderService.createOrder(userId, dto);
        return Result.success(result);
    }

    /**
     * 取消订单
     * 
     * @param id             订单ID
     * @param authentication 认证信息
     * @return 取消结果
     */
    @PostMapping("/cancel/{id}")
    @ApiOperation("取消订单")
    public Result<Void> cancelOrder(@PathVariable Long id,
                                    Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        boolean success = orderService.cancelOrder(userId, id);
        return success ? Result.success() : Result.error("取消失败");
    }

    /**
     * 支付订单
     * 
     * @param id             订单ID
     * @param authentication 认证信息
     * @return 支付结果
     */
    @PostMapping("/pay/{id}")
    @ApiOperation("支付订单")
    public Result<Void> payOrder(@PathVariable Long id,
                                 Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        boolean success = orderService.payOrder(userId, id);
        return success ? Result.success() : Result.error("支付失败");
    }

    /**
     * 确认收货
     * 
     * @param id             订单ID
     * @param authentication 认证信息
     * @return 确认结果
     */
    @PostMapping("/receive/{id}")
    @ApiOperation("确认收货")
    public Result<Void> confirmReceive(@PathVariable Long id,
                                       Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        boolean success = orderService.confirmReceive(userId, id);
        return success ? Result.success() : Result.error("确认失败");
    }

    /**
     * 获取订单详情
     * 
     * @param id             订单ID
     * @param authentication 认证信息
     * @return 订单详情
     */
    @GetMapping("/detail/{id}")
    @ApiOperation("订单详情")
    public Result<OrderVO> getOrderDetail(@PathVariable Long id,
                                          Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        OrderVO order = orderService.getOrderDetail(userId, id);
        return Result.success(order);
    }

    /**
     * 获取订单列表
     * 
     * @param status         订单状态（可选）
     * @param pageNum        页码
     * @param pageSize       每页条数
     * @param authentication 认证信息
     * @return 分页结果
     */
    @GetMapping("/list")
    @ApiOperation("订单列表")
    public Result<PageResult<OrderVO>> getOrderList(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        PageResult<OrderVO> result = orderService.getOrderList(userId, status, pageNum, pageSize);
        return Result.success(result);
    }
}
