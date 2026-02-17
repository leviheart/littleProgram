package com.securitytag.mall.config;

import com.securitytag.mall.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

/**
 * ========================================
 * JWT认证过滤器
 * ========================================
 * 
 * 功能概述：
 * 拦截所有HTTP请求，从请求头中提取JWT令牌，
 * 验证令牌有效性，并将用户信息存入SecurityContext。
 * 
 * 执行流程：
 * 1. 从请求头中获取Authorization字段
 * 2. 提取Bearer后面的JWT令牌
 * 3. 验证令牌有效性
 * 4. 从令牌中解析用户ID
 * 5. 创建Authentication对象并存入SecurityContext
 * 
 * 请求头格式：
 * Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /**
     * JWT工具类
     */
    private final JwtUtils jwtUtils;

    /**
     * 构造函数
     * 
     * @param jwtUtils JWT工具类
     */
    public JwtAuthenticationFilter(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    /**
     * 过滤器核心方法
     * 
     * 每个请求都会执行此方法，进行JWT令牌验证。
     * 
     * @param request     HTTP请求
     * @param response    HTTP响应
     * @param filterChain 过滤器链
     * @throws ServletException Servlet异常
     * @throws IOException      IO异常
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            // 1. 从请求头获取JWT令牌
            String token = getTokenFromRequest(request);
            
            // 2. 验证令牌并设置认证信息
            if (StringUtils.hasText(token) && jwtUtils.validateToken(token)) {
                // 从令牌中获取用户ID
                Long userId = jwtUtils.getUserIdFromToken(token);
                
                if (userId != null) {
                    // 创建认证对象
                    // 这里使用用户ID作为principal
                    // 权限暂时设为USER，后续可从数据库读取
                    UsernamePasswordAuthenticationToken authentication = 
                            new UsernamePasswordAuthenticationToken(
                                    userId,                           // principal：用户ID
                                    null,                             // credentials：密码（不需要）
                                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))  // authorities：权限列表
                            );
                    
                    // 将认证信息存入SecurityContext
                    // 后续可以通过SecurityContextHolder获取用户信息
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    
                    log.debug("用户认证成功，userId={}", userId);
                }
            }
        } catch (Exception e) {
            // 认证失败，记录日志但不抛出异常
            // 让请求继续执行，由后续的授权检查决定是否拒绝访问
            log.error("JWT认证失败：{}", e.getMessage());
        }
        
        // 继续执行过滤器链
        filterChain.doFilter(request, response);
    }

    /**
     * 从请求头中提取JWT令牌
     * 
     * 请求头格式：Authorization: Bearer {token}
     * 需要去掉"Bearer "前缀，只保留令牌部分
     * 
     * @param request HTTP请求
     * @return JWT令牌，如果不存在则返回null
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        // 获取Authorization请求头
        String bearerToken = request.getHeader("Authorization");
        
        // 判断是否以"Bearer "开头
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            // 去掉"Bearer "前缀，返回令牌部分
            return bearerToken.substring(7);
        }
        
        return null;
    }
}
