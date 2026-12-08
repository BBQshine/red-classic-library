package com.example.redclassic.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码加密配置。
 *
 * <p>数据库中 sys_user.password 保存的是 BCrypt 摘要，登录时不能直接比较明文，
 * 必须通过 {@link PasswordEncoder#matches(CharSequence, String)} 校验。</p>
 *
 * <p>这里只引入 spring-security-crypto，不启用 Spring Security 的登录页、
 * 过滤器链和 CSRF 校验，避免课程设计项目被默认安全配置拦截。</p>
 */
@Configuration
public class PasswordConfig {

    /**
     * BCrypt 每次加密都会自动生成随机盐，同一明文得到的摘要也不同。
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
