package com.example.redclassic;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * “红色经典”图书资源管理系统启动类。
 *
 * <p>项目采用 Spring Boot + Spring MVC + MyBatis-Plus + MySQL + Thymeleaf 技术栈，
 * 整体遵循 Controller -> Service -> Mapper 的三层架构。</p>
 *
 * <p>启动前请先执行 {@code src/main/resources/db/red_classic_library.sql}
 * 初始化数据库，并在 {@code application.yml} 或环境变量中配置正确的数据库账号。</p>
 */
@SpringBootApplication
@MapperScan("com.example.redclassic.mapper")
@EnableScheduling
public class RedClassicLibraryApplication {

    public static void main(String[] args) {
        SpringApplication.run(RedClassicLibraryApplication.class, args);
    }
}
