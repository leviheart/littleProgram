package com.securitytag.mall.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.securitytag.mall.common.ResultCode;
import com.securitytag.mall.dto.*;
import com.securitytag.mall.entity.User;
import com.securitytag.mall.exception.BusinessException;
import com.securitytag.mall.mapper.UserMapper;
import com.securitytag.mall.service.UserService;
import com.securitytag.mall.utils.JwtUtils;
import com.securitytag.mall.vo.LoginVO;
import com.securitytag.mall.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ========================================
 * 用户服务实现类
 * ========================================
 * 
 * 功能概述：
 * 实现用户相关的业务逻辑，包括登录、注册、信息管理等。
 * 
 * 技术要点：
 * 1. 微信登录：调用微信API获取openid
 * 2. 验证码：使用内存存储（生产环境建议使用Redis）
 * 3. 密码加密：使用BCrypt算法
 * 4. 令牌生成：使用JWT
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    /**
     * 用户数据访问
     */
    @Autowired
    private UserMapper userMapper;

    /**
     * JWT工具类
     */
    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 密码加密器
     */
    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 微信小程序AppID
     */
    @Value("${wechat.appid}")
    private String wechatAppid;

    /**
     * 微信小程序Secret
     */
    @Value("${wechat.secret}")
    private String wechatSecret;

    /**
     * 微信登录接口地址
     */
    @Value("${wechat.login-url}")
    private String wechatLoginUrl;

    /**
     * 验证码缓存（内存存储，生产环境建议使用Redis）
     * key: 手机号
     * value: 验证码_过期时间戳
     */
    private static final Map<String, String> CODE_CACHE = new ConcurrentHashMap<>();

    /**
     * 验证码有效期（毫秒）
     */
    private static final long CODE_EXPIRE_MS = 5 * 60 * 1000;

    /**
     * 微信小程序登录
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO wechatLogin(WechatLoginDTO dto) {
        log.info("微信登录开始，code={}", dto.getCode());

        String openid = getWechatOpenid(dto.getCode());
        if (!StringUtils.hasText(openid)) {
            throw new BusinessException(ResultCode.WECHAT_LOGIN_ERROR, "获取微信用户信息失败");
        }

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getOpenid, openid);
        User user = userMapper.selectOne(queryWrapper);

        boolean isNewUser = false;
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname() : "微信用户");
            user.setAvatar(dto.getAvatar());
            user.setGender(dto.getGender() != null ? dto.getGender() : 0);
            user.setStatus(1);
            userMapper.insert(user);
            isNewUser = true;
            log.info("新用户注册成功，userId={}", user.getId());
        }

        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        if (!isNewUser) {
            boolean needUpdate = false;
            if (StringUtils.hasText(dto.getNickname()) && !dto.getNickname().equals(user.getNickname())) {
                user.setNickname(dto.getNickname());
                needUpdate = true;
            }
            if (StringUtils.hasText(dto.getAvatar()) && !dto.getAvatar().equals(user.getAvatar())) {
                user.setAvatar(dto.getAvatar());
                needUpdate = true;
            }
            if (needUpdate) {
                userMapper.updateById(user);
            }
        }

        user.setLastLoginTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        userMapper.updateById(user);

        String token = jwtUtils.generateToken(user.getId());
        return buildLoginVO(user, token);
    }

    /**
     * 手机号+验证码登录
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO phoneLogin(PhoneLoginDTO dto) {
        log.info("手机号登录开始，phone={}", maskPhone(dto.getPhone()));

        verifyCode(dto.getPhone(), dto.getCode());

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getPhone, dto.getPhone());
        User user = userMapper.selectOne(queryWrapper);

        if (user == null) {
            user = new User();
            user.setPhone(dto.getPhone());
            user.setNickname(maskPhone(dto.getPhone()));
            user.setStatus(1);
            userMapper.insert(user);
            log.info("新用户注册成功，userId={}", user.getId());
        }

        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        user.setLastLoginTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        userMapper.updateById(user);

        CODE_CACHE.remove(dto.getPhone());

        String token = jwtUtils.generateToken(user.getId());
        return buildLoginVO(user, token);
    }

    /**
     * 发送短信验证码
     */
    @Override
    public boolean sendCode(SendCodeDTO dto) {
        log.info("发送验证码，phone={}, type={}", maskPhone(dto.getPhone()), dto.getType());

        String code = RandomUtil.randomNumbers(6);
        log.info("验证码已生成：phone={}, code={}", maskPhone(dto.getPhone()), code);
        
        String cacheValue = code + "_" + (System.currentTimeMillis() + CODE_EXPIRE_MS);
        CODE_CACHE.put(dto.getPhone(), cacheValue);

        log.info("【开发模式】验证码：{}", code);

        return true;
    }

    /**
     * 用户注册
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO register(RegisterDTO dto) {
        log.info("用户注册开始，phone={}", maskPhone(dto.getPhone()));

        verifyCode(dto.getPhone(), dto.getCode());

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getPhone, dto.getPhone());
        if (userMapper.selectCount(queryWrapper) > 0) {
            throw new BusinessException(ResultCode.PHONE_ALREADY_BIND, "该手机号已注册");
        }

        User user = new User();
        user.setPhone(dto.getPhone());
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname() : maskPhone(dto.getPhone()));
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setStatus(1);
        userMapper.insert(user);
        log.info("用户注册成功，userId={}", user.getId());

        CODE_CACHE.remove(dto.getPhone());

        String token = jwtUtils.generateToken(user.getId());
        return buildLoginVO(user, token);
    }

    /**
     * 获取用户信息
     */
    @Override
    public UserVO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        return convertToUserVO(user);
    }

    /**
     * 更新用户信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUserInfo(Long userId, UpdateUserDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        if (StringUtils.hasText(dto.getNickname())) {
            user.setNickname(dto.getNickname());
        }
        if (StringUtils.hasText(dto.getAvatar())) {
            user.setAvatar(dto.getAvatar());
        }
        if (dto.getGender() != null) {
            user.setGender(dto.getGender());
        }
        if (StringUtils.hasText(dto.getBirthday())) {
            user.setBirthday(dto.getBirthday());
        }

        return userMapper.updateById(user) > 0;
    }

    /**
     * 根据ID获取用户实体
     */
    @Override
    public User getById(Long userId) {
        return userMapper.selectById(userId);
    }

    /**
     * 调用微信API获取openid
     */
    private String getWechatOpenid(String code) {
        try {
            String url = String.format("%s?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                    wechatLoginUrl, wechatAppid, wechatSecret, code);
            
            String response = HttpUtil.get(url);
            log.debug("微信登录响应：{}", response);
            
            JSONObject json = JSON.parseObject(response);
            if (json.containsKey("openid")) {
                return json.getString("openid");
            } else {
                log.error("微信登录失败：{}", response);
                return null;
            }
        } catch (Exception e) {
            log.error("调用微信登录接口异常", e);
            return null;
        }
    }

    /**
     * 验证验证码
     */
    private void verifyCode(String phone, String code) {
        String cacheValue = CODE_CACHE.get(phone);
        
        if (!StringUtils.hasText(cacheValue)) {
            throw new BusinessException(ResultCode.VERIFY_CODE_EXPIRED);
        }
        
        String[] parts = cacheValue.split("_");
        if (parts.length != 2) {
            throw new BusinessException(ResultCode.VERIFY_CODE_ERROR);
        }
        
        String cachedCode = parts[0];
        long expireTime = Long.parseLong(parts[1]);
        
        if (System.currentTimeMillis() > expireTime) {
            CODE_CACHE.remove(phone);
            throw new BusinessException(ResultCode.VERIFY_CODE_EXPIRED);
        }
        
        if (!code.equals(cachedCode)) {
            throw new BusinessException(ResultCode.VERIFY_CODE_ERROR);
        }
    }

    /**
     * 构建登录响应VO
     */
    private LoginVO buildLoginVO(User user, String token) {
        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setPhone(maskPhone(user.getPhone()));
        vo.setToken(token);
        vo.setTokenExpire(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L);
        return vo;
    }

    /**
     * 手机号脱敏
     */
    private String maskPhone(String phone) {
        if (!StringUtils.hasText(phone) || phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    /**
     * 将用户实体转换为VO
     */
    private UserVO convertToUserVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        vo.setPhone(maskPhone(user.getPhone()));
        return vo;
    }
}
