package com.campusmeal.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * springdoc 接口文档配置：Swagger UI 地址 http://localhost:8080/swagger-ui/index.html
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI campusMealOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("校园点餐系统 API")
                .description("校园餐饮点餐系统后端接口，统一响应 { code, message, data }，成功 code=0")
                .version("1.0.0"));
    }
}
