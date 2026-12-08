package com.example.redclassic.service;

import com.example.redclassic.dto.LoginDTO;
import com.example.redclassic.dto.ProfileDTO;
import com.example.redclassic.dto.RegisterDTO;
import com.example.redclassic.vo.LoginVO;
import com.example.redclassic.vo.ProfileVO;

/**
 * 用户业务接口。
 *
 * <p>Controller 只依赖接口，不直接依赖 Mapper 或实现类，符合“面向接口编程”的分层思想。</p>
 */
public interface UserService {

    /**
     * 校验用户名和密码，成功后返回登录用户信息。
     *
     * @param loginDTO 登录参数
     * @return 脱敏后的登录用户信息
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 注册学生读者账号，并授予学生角色。
     *
     * @param registerDTO 注册表单
     * @return 新账号的登录信息，可用于注册后自动登录
     */
    LoginVO register(RegisterDTO registerDTO);

    /**
     * 查询个人资料。
     *
     * @param userId 当前登录用户 ID
     * @return 不含密码的个人资料
     */
    ProfileVO getProfile(Long userId);

    /**
     * 修改个人资料。
     *
     * @param userId     当前登录用户 ID
     * @param profileDTO 可修改字段
     */
    void updateProfile(Long userId, ProfileDTO profileDTO);

    /**
     * 修改登录密码。
     *
     * @param userId      当前登录用户 ID
     * @param oldPassword 原密码
     * @param newPassword 新密码
     */
    void changePassword(Long userId, String oldPassword, String newPassword);
}
