package com.example.redclassic.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 配置。
 *
 * <p>注册后台登录拦截器，把“浏览”和“维护”两类页面分开：
 * 图书列表、详情、首页公开访问；新增、修改、删除、后台看板需要管理员或馆员登录。</p>
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final LoginInterceptor loginInterceptor;
    private final ApiAuthInterceptor apiAuthInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 先做 /api/** 的 JSON 鉴权，再做页面路径的登录/角色拦截
        registry.addInterceptor(apiAuthInterceptor)
                .addPathPatterns("/api/**")
                .order(0);

        registry.addInterceptor(loginInterceptor)
                .addPathPatterns(
                        "/admin/**",
                        "/books/new",
                        "/books/*/edit",
                        "/books/*/delete",
                        "/books/save",
                        "/books/*/update",
                        "/profile",
                        "/my/**"
                )
                .order(1);
    }
}
