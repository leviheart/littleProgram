package com.securitytag.mall.controller;

import com.securitytag.mall.common.Result;
import com.securitytag.mall.dto.*;
import com.securitytag.mall.service.UserService;
import com.securitytag.mall.vo.LoginVO;
import com.securitytag.mall.vo.UserVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * ========================================
 * 用户控制器
 * ========================================
 * 
 * 功能概述：
 * 处理用户相关的HTTP请求，包括登录、注册、信息管理等。
 * 
 * 接口列表：
 * POST /api/user/wechat-login    - 微信登录
 * POST /api/user/phone-login     - 手机号登录
 * POST /api/user/register        - 用户注册
 * POST /api/user/send-code       - 发送验证码
 * GET  /api/user/info            - 获取用户信息
 * PUT  /api/user/info            - 更新用户信息
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/user")
@Api(tags = "用户模块")
public class UserController {

    /**
     * 用户服务
     */
    @Autowired
    private UserService userService;

    /**
     * 微信小程序登录
     * 
     * 前端调用wx.login()获取code后，调用此接口完成登录。
     * 如果用户不存在，会自动创建新用户。
     * 
     * @param dto 微信登录请求参数
     * @return 登录响应（包含用户信息和JWT令牌）
     */
    @PostMapping("/wechat-login")
    @ApiOperation("微信登录")
    public Result<LoginVO> wechatLogin(@Validated @RequestBody WechatLoginDTO dto) {
        log.info("微信登录请求，code={}", dto.getCode());
        LoginVO loginVO = userService.wechatLogin(dto);
        return Result.success(loginVO);
    }

    /**
     * 手机号+验证码登录
     * 
     * 用户输入手机号和验证码进行登录。
     * 如果用户不存在，会自动创建新用户。
     * 
     * @param dto 手机号登录请求参数
     * @return 登录响应（包含用户信息和JWT令牌）
     */
    @PostMapping("/phone-login")
    @ApiOperation("手机号登录")
    public Result<LoginVO> phoneLogin(@Validated @RequestBody PhoneLoginDTO dto) {
        log.info("手机号登录请求，phone={}", dto.getPhone());
        LoginVO loginVO = userService.phoneLogin(dto);
        return Result.success(loginVO);
    }

    /**
     * 发送短信验证码
     * 
     * 向指定手机号发送6位数字验证码。
     * 验证码有效期5分钟。
     * 
     * @param dto 发送验证码请求参数
     * @return 发送结果
     */
    @PostMapping("/send-code")
    @ApiOperation("发送验证码")
    public Result<Void> sendCode(@Validated @RequestBody SendCodeDTO dto) {
        log.info("发送验证码请求，phone={}", dto.getPhone());
        boolean success = userService.sendCode(dto);
        return success ? Result.success() : Result.error("发送失败");
    }

    /**
     * 用户注册
     * 
     * 使用手机号+验证码+密码进行注册。
     * 
     * @param dto 注册请求参数
     * @return 登录响应（包含用户信息和JWT令牌）
     */
    @PostMapping("/register")
    @ApiOperation("用户注册")
    public Result<LoginVO> register(@Validated @RequestBody RegisterDTO dto) {
        log.info("用户注册请求，phone={}", dto.getPhone());
        LoginVO loginVO = userService.register(dto);
        return Result.success(loginVO);
    }

    /**
     * 获取当前登录用户信息
     * 
     * 从JWT令牌中获取用户ID，查询用户详细信息。
     * 
     * @param authentication 认证信息（由Spring Security注入）
     * @return 用户信息
     */
    @GetMapping("/info")
    @ApiOperation("获取用户信息")
    public Result<UserVO> getUserInfo(Authentication authentication) {
        // 从认证信息中获取用户ID
        Long userId = (Long) authentication.getPrincipal();
        UserVO userVO = userService.getUserInfo(userId);
        return Result.success(userVO);
    }

    /**
     * 更新用户信息
     * 
     * 更新当前登录用户的昵称、头像、性别、生日等信息。
     * 
     * @param dto            更新请求参数
     * @param authentication 认证信息
     * @return 更新结果
     */
    @PutMapping("/info")
    @ApiOperation("更新用户信息")
    public Result<Void> updateUserInfo(@Validated @RequestBody UpdateUserDTO dto,
                                       Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        boolean success = userService.updateUserInfo(userId, dto);
        return success ? Result.success() : Result.error("更新失败");
    }
}
