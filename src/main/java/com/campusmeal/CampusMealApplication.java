package com.campusmeal;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 校园点餐系统启动类。
 */
@Slf4j
@SpringBootApplication
public class CampusMealApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusMealApplication.class, args);
        log.info("========================================================");
        log.info("  ✅ 网站启动成功 —— 校园食光点餐系统");
        log.info("  前端页面: http://localhost:5173");
        log.info("  接口文档: http://localhost:8080/swagger-ui/index.html");
        log.info("  演示账号: user1 / 123456（顾客）  admin / 123456（商家）");
        log.info("========================================================");
    }
}
