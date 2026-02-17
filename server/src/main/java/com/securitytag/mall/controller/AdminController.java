package com.securitytag.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.securitytag.mall.common.Result;
import com.securitytag.mall.entity.User;
import com.securitytag.mall.entity.Product;
import com.securitytag.mall.entity.Order;
import com.securitytag.mall.mapper.UserMapper;
import com.securitytag.mall.mapper.ProductMapper;
import com.securitytag.mall.mapper.OrderMapper;
import com.securitytag.mall.utils.JwtUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/admin")
@Api(tags = "管理后台")
public class AdminController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/login")
    @ApiOperation("管理员登录")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String password = params.get("password");
        
        log.info("管理员登录请求，phone={}", phone);
        
        if (phone == null || password == null) {
            return Result.error("用户名或密码不能为空");
        }
        
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        User user = userMapper.selectOne(queryWrapper);
        
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        if (!passwordEncoder.matches(password, user.getPassword())) {
            return Result.error("密码错误");
        }
        
        String token = jwtUtils.generateToken(user.getId());
        
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userInfo", Map.of(
            "id", user.getId(),
            "nickname", user.getNickname() != null ? user.getNickname() : "管理员",
            "phone", user.getPhone(),
            "avatar", user.getAvatar() != null ? user.getAvatar() : ""
        ));
        
        return Result.success(data);
    }

    @GetMapping("/statistics")
    @ApiOperation("获取统计数据")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        Long userCount = userMapper.selectCount(new QueryWrapper<User>().eq("deleted", 0));
        Long productCount = productMapper.selectCount(new QueryWrapper<Product>().eq("deleted", 0));
        Long orderCount = orderMapper.selectCount(new QueryWrapper<Order>().eq("deleted", 0));
        
        stats.put("userCount", userCount);
        stats.put("productCount", productCount);
        stats.put("orderCount", orderCount);
        stats.put("totalSales", BigDecimal.valueOf(125680.00));
        
        stats.put("todayOrders", 12);
        stats.put("todaySales", BigDecimal.valueOf(3580.00));
        stats.put("todayUsers", 5);
        
        return Result.success(stats);
    }
}
