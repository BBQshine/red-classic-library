package com.example.redclassic.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置。
 *
 * <p>分页查询必须注册分页插件，否则 {@code selectPage} 不会自动拼接 LIMIT，
 * 而是把所有记录查回内存后再分页。</p>
 */
@Configuration
public class MybatisPlusConfig {

    /**
     * 注册分页拦截器。
     *
     * <p>限制单页最大 100 条，防止前端传入过大的 pageSize 造成慢查询；
     * 页码越界时不自动跳回第一页，便于前端明确知道请求参数有问题。</p>
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(DbType.MYSQL);
        pagination.setMaxLimit(100L);
        pagination.setOverflow(false);
        interceptor.addInnerInterceptor(pagination);

        return interceptor;
    }
}
