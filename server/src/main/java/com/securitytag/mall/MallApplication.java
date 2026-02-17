package com.securitytag.mall;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ========================================
 * 防盗标签商城后端服务启动类
 * ========================================
 * 
 * 功能概述：
 * 这是Spring Boot应用程序的主入口类，负责启动整个后端服务。
 * 
 * 主要职责：
 * 1. 启动Spring Boot应用程序
 * 2. 扫描并注册所有的Mapper接口（MyBatis-Plus）
 * 3. 自动配置Spring容器和依赖注入
 * 
 * 启动方式：
 * 直接运行此类的main方法即可启动服务
 * 默认端口：8080（可在application.yml中修改）
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@SpringBootApplication
@MapperScan("com.securitytag.mall.mapper")
public class MallApplication {

    /**
     * 应用程序主入口方法
     * 
     * @param args 命令行参数（暂未使用）
     */
    public static void main(String[] args) {
        SpringApplication.run(MallApplication.class, args);
    }
}
