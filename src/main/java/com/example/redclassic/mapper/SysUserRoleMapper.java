package com.example.redclassic.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户角色关联 Mapper。
 *
 * <p>关联表使用联合主键，MyBatis-Plus 的通用 Mapper 不便直接操作，
 * 因此这里只提供一个明确的授权插入语句。</p>
 */
@Mapper
public interface SysUserRoleMapper {

    @Insert("INSERT INTO sys_user_role (user_id, role_id) VALUES (#{userId}, #{roleId})")
    int insert(@Param("userId") Long userId, @Param("roleId") Long roleId);
}
