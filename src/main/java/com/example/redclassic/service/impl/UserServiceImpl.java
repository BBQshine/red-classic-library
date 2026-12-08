package com.example.redclassic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.redclassic.dto.LoginDTO;
import com.example.redclassic.dto.ProfileDTO;
import com.example.redclassic.dto.RegisterDTO;
import com.example.redclassic.entity.SysRole;
import com.example.redclassic.entity.User;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.mapper.SysRoleMapper;
import com.example.redclassic.mapper.SysUserRoleMapper;
import com.example.redclassic.mapper.UserMapper;
import com.example.redclassic.service.UserService;
import com.example.redclassic.vo.LoginVO;
import com.example.redclassic.vo.ProfileVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 用户业务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * 登录校验流程：
     * <ol>
     *     <li>按用户名查询用户；</li>
     *     <li>使用 BCrypt 校验明文密码与数据库摘要是否匹配；</li>
     *     <li>检查账号是否被禁用；</li>
     *     <li>更新最后登录时间并返回脱敏信息。</li>
     * </ol>
     *
     * <p>用户名不存在和密码错误统一返回“用户名或密码错误”，避免攻击者通过提示
     * 判断某个账号是否存在。</p>
     */
    @Override
    public LoginVO login(LoginDTO loginDTO) {
        String username = loginDTO.getUsername().trim();
        LambdaQueryWrapper<User> query = Wrappers.<User>lambdaQuery()
                .eq(User::getUsername, username)
                .last("LIMIT 1");
        User user = userMapper.selectOne(query);

        if (user == null || !passwordMatches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(403, "账号已被禁用，请联系管理员");
        }

        // 只更新最后登录时间，避免把整个实体（含密码摘要）重新写回数据库
        LambdaUpdateWrapper<User> update = Wrappers.<User>lambdaUpdate()
                .eq(User::getUserId, user.getUserId())
                .set(User::getLastLoginAt, LocalDateTime.now());
        userMapper.update(null, update);

        log.info("用户登录成功：userId={}, username={}, userType={}",
                user.getUserId(), user.getUsername(), user.getUserType());
        return LoginVO.from(user);
    }

    /**
     * 注册学生读者账号。
     *
     * <p>注册入口只允许创建学生角色，userType、status、creditScore 全部由服务端赋值，
     * 不读取表单中的同名字段。账号和借阅证号都做唯一性校验，最后在同一事务中写入
     * 用户表与用户角色关联表。</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO register(RegisterDTO registerDTO) {
        String username = registerDTO.getUsername().trim();
        String readerNo = registerDTO.getReaderNo().trim();

        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException(400, "两次输入的密码不一致");
        }
        if (usernameExists(username, null)) {
            throw new BusinessException(400, "该登录账号已被使用，请更换一个");
        }
        if (readerNoExists(readerNo, null)) {
            throw new BusinessException(400, "该借阅证号已注册，请核对后重试");
        }

        SysRole studentRole = sysRoleMapper.selectOne(Wrappers.<SysRole>lambdaQuery()
                .eq(SysRole::getRoleCode, "ROLE_STUDENT")
                .last("LIMIT 1"));
        if (studentRole == null) {
            throw new BusinessException(500, "系统缺少学生角色，请联系管理员");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setRealName(registerDTO.getRealName().trim());
        user.setUserType(3);
        user.setReaderNo(readerNo);
        user.setGender(registerDTO.getGender() == null ? 0 : registerDTO.getGender());
        user.setCollege(trimToNull(registerDTO.getCollege()));
        user.setMajor(trimToNull(registerDTO.getMajor()));
        user.setClassName(trimToNull(registerDTO.getClassName()));
        user.setPhone(trimToNull(registerDTO.getPhone()));
        user.setEmail(trimToNull(registerDTO.getEmail()));
        user.setCreditScore(100);
        user.setStatus(1);
        userMapper.insert(user);

        sysUserRoleMapper.insert(user.getUserId(), studentRole.getRoleId());
        log.info("读者注册成功：userId={}, username={}, readerNo={}",
                user.getUserId(), username, readerNo);
        return LoginVO.from(user);
    }

    @Override
    public ProfileVO getProfile(Long userId) {
        return ProfileVO.from(requireUser(userId));
    }

    /**
     * 修改个人资料。
     *
     * <p>只更新联系方式与学院信息，用户名、借阅证号、角色、信用分均不允许通过该入口修改。</p>
     */
    @Override
    public void updateProfile(Long userId, ProfileDTO profileDTO) {
        requireUser(userId);

        LambdaUpdateWrapper<User> update = Wrappers.<User>lambdaUpdate()
                .eq(User::getUserId, userId)
                .set(User::getRealName, profileDTO.getRealName().trim())
                .set(User::getGender, profileDTO.getGender() == null ? 0 : profileDTO.getGender())
                .set(User::getCollege, trimToNull(profileDTO.getCollege()))
                .set(User::getMajor, trimToNull(profileDTO.getMajor()))
                .set(User::getClassName, trimToNull(profileDTO.getClassName()))
                .set(User::getPhone, trimToNull(profileDTO.getPhone()))
                .set(User::getEmail, trimToNull(profileDTO.getEmail()));
        userMapper.update(null, update);
        log.info("个人资料已更新：userId={}", userId);
    }

    /**
     * 修改密码：先校验原密码，再写入新的 BCrypt 摘要。
     */
    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = requireUser(userId);
        if (!passwordMatches(oldPassword, user.getPassword())) {
            throw new BusinessException(400, "原密码不正确");
        }
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 32) {
            throw new BusinessException(400, "新密码长度需为 6-32 位");
        }
        if (passwordMatches(newPassword, user.getPassword())) {
            throw new BusinessException(400, "新密码不能与原密码相同");
        }

        LambdaUpdateWrapper<User> update = Wrappers.<User>lambdaUpdate()
                .eq(User::getUserId, userId)
                .set(User::getPassword, passwordEncoder.encode(newPassword));
        userMapper.update(null, update);
        log.info("用户修改密码成功：userId={}", userId);
    }

    private User requireUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user;
    }

    private boolean usernameExists(String username, Long excludeUserId) {
        LambdaQueryWrapper<User> query = Wrappers.<User>lambdaQuery()
                .eq(User::getUsername, username);
        if (excludeUserId != null) {
            query.ne(User::getUserId, excludeUserId);
        }
        return userMapper.selectCount(query) > 0;
    }

    private boolean readerNoExists(String readerNo, Long excludeUserId) {
        LambdaQueryWrapper<User> query = Wrappers.<User>lambdaQuery()
                .eq(User::getReaderNo, readerNo);
        if (excludeUserId != null) {
            query.ne(User::getUserId, excludeUserId);
        }
        return userMapper.selectCount(query) > 0;
    }

    /**
     * 安全地校验密码。
     *
     * <p>如果数据库中的摘要格式损坏，BCrypt 可能抛出 IllegalArgumentException，
     * 这里统一当作“密码不匹配”处理，避免把底层异常暴露给前端。</p>
     */
    private boolean passwordMatches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null || encodedPassword.isBlank()) {
            return false;
        }
        try {
            return passwordEncoder.matches(rawPassword, encodedPassword);
        } catch (IllegalArgumentException ex) {
            log.warn("数据库中的密码摘要格式不正确", ex);
            return false;
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
