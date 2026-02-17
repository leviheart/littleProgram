package com.securitytag.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.securitytag.mall.common.Result;
import com.securitytag.mall.entity.User;
import com.securitytag.mall.mapper.UserMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/admin/user")
@Api(tags = "管理后台-用户管理")
public class AdminUserController {

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/list")
    @ApiOperation("用户列表")
    public Result<Map<String, Object>> getUserList(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("管理后台查询用户列表，keyword={}, pageNum={}, pageSize={}", keyword, pageNum, pageSize);
        
        Page<User> page = new Page<>(pageNum, pageSize);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.like("nickname", keyword).or().like("phone", keyword);
        }
        queryWrapper.eq("deleted", 0).orderByDesc("create_time");
        
        Page<User> result = userMapper.selectPage(page, queryWrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        data.put("pageNum", pageNum);
        data.put("pageSize", pageSize);
        
        return Result.success(data);
    }

    @GetMapping("/{id}")
    @ApiOperation("用户详情")
    public Result<User> getUserDetail(@PathVariable Long id) {
        log.info("管理后台查询用户详情，id={}", id);
        User user = userMapper.selectById(id);
        return Result.success(user);
    }

    @PutMapping("/{id}/status")
    @ApiOperation("更新用户状态")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        log.info("管理后台更新用户状态，id={}, status={}", id, params.get("status"));
        User user = userMapper.selectById(id);
        if (user != null) {
            user.setStatus(params.get("status"));
            userMapper.updateById(user);
        }
        return Result.success();
    }
}
