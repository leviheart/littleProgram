package com.securitytag.mall.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.oas.annotations.EnableOpenApi;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

/**
 * ========================================
 * Swagger API文档配置类
 * ========================================
 * 
 * 功能概述：
 * 配置Swagger API文档生成。
 * 访问地址：http://localhost:9090/api/swagger-ui/index.html
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Configuration
@EnableOpenApi
public class SwaggerConfig {

    @Bean
    public Docket createRestApi() {
        return new Docket(DocumentationType.OAS_30)
                .apiInfo(apiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.securitytag.mall.controller"))
                .paths(PathSelectors.any())
                .build();
    }

    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("防盗标签商城API文档")
                .description("防盗标签商城后端接口文档")
                .version("1.0.0")
                .build();
    }
}
