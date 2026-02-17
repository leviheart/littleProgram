package com.securitytag.mall.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ========================================
 * MyBatis-Plus配置类
 * ========================================
 * 
 * 功能概述：
 * 配置MyBatis-Plus的各种插件和功能。
 * 目前主要配置分页插件，使分页查询生效。
 * 
 * 分页插件使用示例：
 * // 创建分页对象，第1页，每页10条
 * Page<Product> page = new Page<>(1, 10);
 * // 执行分页查询
 * productMapper.selectPage(page, queryWrapper);
 * // 获取分页结果
 * List<Product> records = page.getRecords();  // 当前页数据
 * long total = page.getTotal();               // 总记录数
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Configuration
public class MybatisPlusConfig {

    /**
     * 配置MyBatis-Plus拦截器
     * 
     * 拦截器用于增强MyBatis的功能，如分页、性能分析等。
     * 这里主要配置分页拦截器。
     * 
     * @return MybatisPlusInterceptor 拦截器实例
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        
        // 添加分页拦截器
        // DbType.MYSQL指定数据库类型为MySQL
        // 不同数据库的分页语法不同，需要指定正确的数据库类型
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        
        // 设置最大单页限制数量，-1不受限制
        paginationInterceptor.setMaxLimit(500L);
        
        // 溢出总页数后是否进行处理
        // true：返回第一页
        // false：继续请求
        paginationInterceptor.setOverflow(false);
        
        interceptor.addInnerInterceptor(paginationInterceptor);
        
        return interceptor;
    }
}
