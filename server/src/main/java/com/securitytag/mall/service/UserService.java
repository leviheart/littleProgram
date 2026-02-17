package com.securitytag.mall.service;

import com.securitytag.mall.dto.*;
import com.securitytag.mall.vo.LoginVO;
import com.securitytag.mall.vo.UserVO;

/**
 * ========================================
 * 用户服务接口
 * ========================================
 * 
 * 功能概述：
 * 定义用户相关的业务方法，包括：
 * - 微信登录
 * - 手机号登录
 * - 用户注册
 * - 发送验证码
 * - 获取用户信息
 * - 更新用户信息
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
public interface UserService {

    /**
     * 微信小程序登录
     * 
     * 流程：
     * 1. 使用code调用微信API获取openid
     * 2. 根据openid查询用户，不存在则自动注册
     * 3. 生成JWT令牌
     * 
     * @param dto 微信登录请求参数
     * @return 登录响应（包含用户信息和令牌）
     */
    LoginVO wechatLogin(WechatLoginDTO dto);

    /**
     * 手机号+验证码登录
     * 
     * 流程：
     * 1. 验证验证码是否正确
     * 2. 根据手机号查询用户，不存在则自动注册
     * 3. 生成JWT令牌
     * 
     * @param dto 手机号登录请求参数
     * @return 登录响应（包含用户信息和令牌）
     */
    LoginVO phoneLogin(PhoneLoginDTO dto);

    /**
     * 发送短信验证码
     * 
     * 流程：
     * 1. 生成6位随机验证码
     * 2. 调用短信服务发送验证码
     * 3. 将验证码存入缓存（有效期5分钟）
     * 
     * @param dto 发送验证码请求参数
     * @return 是否发送成功
     */
    boolean sendCode(SendCodeDTO dto);

    /**
     * 用户注册
     * 
     * 流程：
     * 1. 验证验证码是否正确
     * 2. 检查手机号是否已注册
     * 3. 创建用户账号
     * 4. 生成JWT令牌
     * 
     * @param dto 注册请求参数
     * @return 登录响应（包含用户信息和令牌）
     */
    LoginVO register(RegisterDTO dto);

    /**
     * 获取用户信息
     * 
     * @param userId 用户ID
     * @return 用户信息
     */
    UserVO getUserInfo(Long userId);

    /**
     * 更新用户信息
     * 
     * @param userId 用户ID
     * @param dto    更新请求参数
     * @return 是否更新成功
     */
    boolean updateUserInfo(Long userId, UpdateUserDTO dto);

    /**
     * 根据ID获取用户实体
     * 
     * @param userId 用户ID
     * @return 用户实体
     */
    com.securitytag.mall.entity.User getById(Long userId);
}
