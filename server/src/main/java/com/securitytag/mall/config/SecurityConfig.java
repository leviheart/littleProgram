package com.securitytag.mall.config;

import com.securitytag.mall.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * ========================================
 * Spring Security安全配置类
 * ========================================
 * 
 * 功能概述：
 * 配置Spring Security的安全策略，包括：
 * 1. 哪些接口需要认证，哪些可以匿名访问
 * 2. 密码加密方式
 * 3. JWT令牌验证过滤器
 * 4. 关闭Session（使用JWT无状态认证）
 * 
 * 安全策略说明：
 * - 公开接口：登录、注册、商品列表、商品详情等
 * - 需要认证：购物车、订单、地址管理、个人中心等
 * - 管理后台接口：需要管理员权限
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 密码加密器
     * 
     * 使用BCrypt算法加密密码，安全性高。
     * BCrypt每次加密会生成不同的盐值，相同密码的加密结果不同。
     * 
     * 使用示例：
     * // 加密密码
     * String encodedPassword = passwordEncoder.encode("123456");
     * // 验证密码
     * boolean matches = passwordEncoder.matches("123456", encodedPassword);
     * 
     * @return BCrypt密码加密器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // 加密强度为10（2^10次迭代）
        return new BCryptPasswordEncoder(10);
    }

    /**
     * 安全过滤器链配置
     * 
     * 配置HTTP请求的安全策略：
     * 1. 关闭CSRF（使用JWT不需要）
     * 2. 关闭Session（无状态认证）
     * 3. 配置接口访问权限
     * 4. 添加JWT过滤器
     * 
     * @param http HttpSecurity对象
     * @return SecurityFilterChain 安全过滤器链
     * @throws Exception 配置异常
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 关闭CSRF保护
            // CSRF（跨站请求伪造）保护主要用于Session认证
            // 使用JWT无状态认证，不需要CSRF保护
            .csrf().disable()
            
            // 关闭Session
            // 使用JWT进行无状态认证，不需要Session
            .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            
            // 配置接口访问权限
            .authorizeRequests()
                // 公开接口：无需认证即可访问
                // 用户相关
                .antMatchers(
                    "/user/wechat-login",        // 微信登录
                    "/user/phone-login",         // 手机号登录
                    "/user/register",            // 用户注册
                    "/user/send-code"            // 发送验证码
                ).permitAll()
                
                // 商品相关：公开接口
                .antMatchers(
                    "/product/list",             // 商品列表
                    "/product/detail/**",        // 商品详情
                    "/product/search",           // 商品搜索
                    "/category/list",            // 分类列表
                    "/category/tree"             // 分类树
                ).permitAll()
                
                // 文件上传：公开接口
                .antMatchers("/file/upload").permitAll()
                
                // 管理后台登录：公开接口
                .antMatchers("/admin/login").permitAll()
                
                // H2控制台：公开访问
                .antMatchers("/h2-console/**").permitAll()
                
                // Swagger文档：公开访问
                .antMatchers(
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v2/api-docs",
                    "/v3/api-docs/**",
                    "/swagger-resources/**",
                    "/webjars/**"
                ).permitAll()
                
                // 静态资源：公开访问
                .antMatchers(
                    "/",
                    "/index.html",
                    "/favicon.ico",
                    "/static/**",
                    "/upload/**"
                ).permitAll()
                
                // 管理后台接口：需要认证（暂时放开方便测试）
                .antMatchers("/admin/**").permitAll()
                
                // 其他所有接口：暂时放开方便测试
                .anyRequest().permitAll()
            .and()
            
            // 添加JWT认证过滤器
            // 在UsernamePasswordAuthenticationFilter之前执行
            .addFilterBefore(new JwtAuthenticationFilter(jwtUtils), 
                    UsernamePasswordAuthenticationFilter.class)
            
            // 禁用缓存和frame限制（H2控制台需要）
            .headers()
                .cacheControl()
                .and()
                .frameOptions().disable();
        
        return http.build();
    }
}
