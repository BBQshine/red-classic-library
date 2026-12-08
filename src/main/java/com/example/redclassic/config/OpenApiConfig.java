package com.example.redclassic.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger 文档配置。
 *
 * <p>启动后访问 {@code /swagger-ui.html} 查看在线接口文档，
 * 访问 {@code /v3/api-docs} 获取 JSON 描述。</p>
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "红色经典图书资源管理系统 API",
                version = "1.0.0",
                description = "JavaEE 企业级开发课程设计：图书检索、借阅、预约、罚金与用户接口。",
                contact = @Contact(name = "课程设计小组")
        )
)
public class OpenApiConfig {
}
