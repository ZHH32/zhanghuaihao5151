package com.campusmeal.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * springdoc 接口文档配置。
 * Swagger UI 地址：
 *   http://localhost:5173/swagger-ui/index.html （推荐，前端代理）
 *   http://localhost:8080/swagger-ui/index.html （后端直连）
 *
 * 服务器说明：
 *   只保留前端代理 5173，Vite 会把 /api、/files、/v3/api-docs、/swagger-ui 转发到后端 8080。
 *
 * 认证：
 *   只有带 🔒 图标的接口需要登录，把返回的令牌贴到右上角「授权」按钮的输入框（不加 "Bearer " 前缀）。
 *   游客接口不再显示多余的锁图标；路径参数已填好示例值（订单 5000、菜品 1001、轮播图 1）。
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI campusMealOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("校园点餐系统 API")
                        .description("统一响应 `{ code, message, data }`，成功 `code=0`；带 🔒 的接口需先登录。")
                        .version("1.0.0"))
                // 只保留一个服务器，避免下拉框里出现多余选项
                .servers(List.of(
                        new Server().url("http://localhost:5173").description("前端代理（需先 npm run dev）")
                ))
                // Bearer 认证方案；只在 Order/Review/Admin 控制器上按需加 🔒
                .schemaRequirement("Authorization", new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .bearerFormat("JWT")
                        .scheme("bearer")
                        .description("登录后返回的 JWT 令牌，直接粘贴即可（自动加 Bearer 前缀）"));
    }
}
