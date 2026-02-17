package com.securitytag.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.securitytag.mall.common.Result;
import com.securitytag.mall.entity.Order;
import com.securitytag.mall.mapper.OrderMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/admin/order")
@Api(tags = "管理后台-订单管理")
public class AdminOrderController {

    @Autowired
    private OrderMapper orderMapper;

    @GetMapping("/list")
    @ApiOperation("订单列表")
    public Result<Map<String, Object>> getOrderList(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("管理后台查询订单列表，status={}, pageNum={}, pageSize={}", status, pageNum, pageSize);
        
        Page<Order> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.eq("deleted", 0).orderByDesc("create_time");
        
        Page<Order> result = orderMapper.selectPage(page, queryWrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        data.put("pageNum", pageNum);
        data.put("pageSize", pageSize);
        
        return Result.success(data);
    }

    @GetMapping("/{id}")
    @ApiOperation("订单详情")
    public Result<Order> getOrderDetail(@PathVariable Long id) {
        log.info("管理后台查询订单详情，id={}", id);
        Order order = orderMapper.selectById(id);
        return Result.success(order);
    }

    @PostMapping("/{id}/ship")
    @ApiOperation("发货")
    public Result<Void> shipOrder(@PathVariable Long id) {
        log.info("管理后台发货，id={}", id);
        Order order = orderMapper.selectById(id);
        if (order != null) {
            order.setStatus(2);
            orderMapper.updateById(order);
        }
        return Result.success();
    }

    @PostMapping("/{id}/cancel")
    @ApiOperation("取消订单")
    public Result<Void> cancelOrder(@PathVariable Long id) {
        log.info("管理后台取消订单，id={}", id);
        Order order = orderMapper.selectById(id);
        if (order != null) {
            order.setStatus(4);
            orderMapper.updateById(order);
        }
        return Result.success();
    }
}
