package com.securitytag.mall.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * ========================================
 * 跨域配置类
 * ========================================
 * 
 * 功能概述：
 * 配置CORS（跨域资源共享），允许前端跨域访问后端API。
 * 
 * 为什么需要跨域配置：
 * 小程序前端和管理后台可能部署在不同的域名或端口，
 * 浏览器出于安全考虑，默认禁止跨域请求。
 * 通过配置CORS，可以允许指定的域名访问后端接口。
 * 
 * 配置说明：
 * - allowedOrigins：允许访问的域名，"*"表示所有域名
 * - allowedMethods：允许的HTTP方法
 * - allowedHeaders：允许的请求头
 * - allowCredentials：是否允许携带Cookie
 * - maxAge：预检请求的缓存时间
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Configuration
public class CorsConfig {

    /**
     * 创建CORS过滤器
     * 
     * 该过滤器会拦截所有请求，为响应添加CORS相关的头信息，
     * 从而允许前端跨域访问。
     * 
     * @return CorsFilter CORS过滤器
     */
    @Bean
    public CorsFilter corsFilter() {
        // 创建CORS配置对象
        CorsConfiguration config = new CorsConfiguration();
        
        // 允许所有域名访问（生产环境建议配置具体域名）
        // 小程序开发工具、管理后台等都可以访问
        config.addAllowedOriginPattern("*");
        
        // 允许携带Cookie等认证信息
        // 如果需要使用Session或JWT Token，必须设置为true
        config.setAllowCredentials(true);
        
        // 允许所有HTTP方法
        // GET：查询数据
        // POST：新增数据
        // PUT：更新数据
        // DELETE：删除数据
        // OPTIONS：预检请求
        config.addAllowedMethod("*");
        
        // 允许所有请求头
        // 包括Authorization（JWT Token）、Content-Type等
        config.addAllowedHeader("*");
        
        // 暴露响应头给前端
        // 前端可以获取这些响应头的值
        config.addExposedHeader("Authorization");
        config.addExposedHeader("Content-Disposition");
        
        // 预检请求的缓存时间（秒）
        // 在此时间内，相同的跨域请求不需要再次发送预检请求
        config.setMaxAge(3600L);
        
        // 创建URL映射配置源
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        
        // 对所有路径应用此CORS配置
        source.registerCorsConfiguration("/**", config);
        
        return new CorsFilter(source);
    }
}
