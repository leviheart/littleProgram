package com.securitytag.mall.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * ========================================
 * JWT令牌工具类
 * ========================================
 * 
 * 功能概述：
 * 提供JWT令牌的生成、解析、验证等功能。
 * 用于用户登录认证，生成Token后前端每次请求携带Token进行身份验证。
 * 
 * JWT令牌结构：
 * JWT由三部分组成，用点号分隔：
 * 1. Header（头部）：声明类型和加密算法
 * 2. Payload（载荷）：存放用户信息（如用户ID）
 * 3. Signature（签名）：防止数据被篡改
 * 
 * 使用流程：
 * 1. 用户登录成功后，调用generateToken()生成Token
 * 2. 前端将Token存储在本地（如localStorage）
 * 3. 前端每次请求在Header中携带Token：Authorization: Bearer {token}
 * 4. 后端拦截器解析Token，获取用户信息
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Slf4j
@Component
public class JwtUtils {

    /**
     * JWT密钥
     * 从配置文件读取，用于签名和验证
     */
    @Value("${jwt.secret}")
    private String secret;

    /**
     * JWT过期时间（毫秒）
     * 从配置文件读取，默认7天
     */
    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * JWT签名密钥对象
     * 使用HS256算法
     */
    private SecretKey secretKey;

    /**
     * 初始化方法
     * 在Bean创建后执行，初始化签名密钥
     */
    @PostConstruct
    public void init() {
        // 将字符串密钥转换为SecretKey对象
        // 密钥长度必须足够（至少256位）
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成JWT令牌
     * 
     * @param userId 用户ID，存入令牌的载荷中
     * @return JWT令牌字符串
     */
    public String generateToken(Long userId) {
        return generateToken(userId, new HashMap<>());
    }

    /**
     * 生成JWT令牌（带额外声明）
     * 
     * @param userId   用户ID
     * @param claims   额外的声明信息
     * @return JWT令牌字符串
     */
    public String generateToken(Long userId, Map<String, Object> claims) {
        // 当前时间
        Date now = new Date();
        // 过期时间
        Date expiryDate = new Date(now.getTime() + expiration);

        // 构建JWT令牌
        JwtBuilder builder = Jwts.builder()
                // 设置主题（用户ID）
                .setSubject(String.valueOf(userId))
                // 设置签发时间
                .setIssuedAt(now)
                // 设置过期时间
                .setExpiration(expiryDate)
                // 设置签名算法和密钥
                .signWith(secretKey, SignatureAlgorithm.HS256);

        // 添加额外的声明
        if (claims != null && !claims.isEmpty()) {
            builder.addClaims(claims);
        }

        return builder.compact();
    }

    /**
     * 从JWT令牌中获取用户ID
     * 
     * @param token JWT令牌
     * @return 用户ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            return Long.parseLong(claims.getSubject());
        }
        return null;
    }

    /**
     * 从JWT令牌中获取所有声明
     * 
     * @param token JWT令牌
     * @return 声明对象
     */
    public Claims getClaimsFromToken(String token) {
        try {
            // 解析JWT令牌
            return Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            log.error("解析JWT令牌失败：{}", e.getMessage());
            return null;
        }
    }

    /**
     * 验证JWT令牌是否有效
     * 
     * @param token JWT令牌
     * @return true表示有效，false表示无效
     */
    public boolean validateToken(String token) {
        try {
            // 尝试解析令牌
            Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (MalformedJwtException e) {
            log.error("无效的JWT令牌：{}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT令牌已过期：{}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("不支持的JWT令牌：{}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT令牌为空：{}", e.getMessage());
        } catch (Exception e) {
            log.error("JWT令牌验证失败：{}", e.getMessage());
        }
        return false;
    }

    /**
     * 判断JWT令牌是否过期
     * 
     * @param token JWT令牌
     * @return true表示已过期，false表示未过期
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            if (claims != null) {
                return claims.getExpiration().before(new Date());
            }
        } catch (Exception e) {
            log.error("判断JWT令牌是否过期失败：{}", e.getMessage());
        }
        return true;
    }

    /**
     * 刷新JWT令牌
     * 生成一个新的令牌，过期时间重新计算
     * 
     * @param token 旧的JWT令牌
     * @return 新的JWT令牌
     */
    public String refreshToken(String token) {
        Long userId = getUserIdFromToken(token);
        if (userId != null) {
            return generateToken(userId);
        }
        return null;
    }
}
