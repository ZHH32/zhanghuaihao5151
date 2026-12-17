package com.campusmeal.config;

import com.campusmeal.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.concurrent.TimeUnit;

/**
 * Web 配置：注册登录拦截器、映射上传文件访问路径 /files/**。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Value("${file.upload-path}")
    private String uploadPath;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                // 注册登录、游客浏览、上传文件访问、接口文档不需要登录
                .excludePathPatterns(
                        "/api/auth/**",
                        "/api/banners",
                        "/api/products",
                        "/api/products/*",
                        "/api/products/*/reviews",
                        "/files/**",
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/v3/api-docs/**",
                        "/error",
                        "/favicon.ico");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 访问 /files/2026/12/09/xxx.png 时读取上传目录里的文件
        // must-revalidate：浏览器必须在使用缓存前跟服务器确认文件没变，图片更新后立刻生效
        registry.addResourceHandler("/files/**")
                .addResourceLocations("file:" + uploadPath)
                .setCacheControl(CacheControl.maxAge(10, TimeUnit.SECONDS).cachePublic().mustRevalidate());
    }
}
