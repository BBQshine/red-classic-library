package com.example.redclassic.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.redclassic.entity.User;

/**
 * 用户表数据访问接口。
 *
 * <p>继承 MyBatis-Plus 的 {@link BaseMapper} 后即可获得单表增删改查、条件查询等方法，
 * 当前登录场景只需要按用户名查询，因此不额外编写 XML。</p>
 */
public interface UserMapper extends BaseMapper<User> {
}
