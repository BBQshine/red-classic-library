package com.example.redclassic.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.redclassic.entity.SysConfig;
import com.example.redclassic.entity.SysLog;
import com.example.redclassic.entity.SysRole;
import com.example.redclassic.entity.User;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.mapper.SysConfigMapper;
import com.example.redclassic.mapper.SysLogMapper;
import com.example.redclassic.mapper.SysRoleMapper;
import com.example.redclassic.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 超级管理员专属的系统管理业务。
 *
 * <p>包含后台账号维护、系统参数维护、角色清单和最近操作日志。
 * 图书管理员不能访问本类对应的页面，权限由 LoginInterceptor 统一拦截。</p>
 */
@Service
@RequiredArgsConstructor
public class SystemAdminService {

    private final UserMapper userMapper;
    private final SysConfigMapper sysConfigMapper;
    private final SysLogMapper sysLogMapper;
    private final SysRoleMapper sysRoleMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * 后台账号：超级管理员和图书管理员。
     */
    public List<User> listStaff() {
        return userMapper.selectList(Wrappers.<User>lambdaQuery()
                .in(User::getUserType, 1, 2)
                .orderByAsc(User::getUserType)
                .orderByAsc(User::getUserId));
    }

    public List<SysRole> listRoles() {
        return sysRoleMapper.selectList(Wrappers.<SysRole>lambdaQuery()
                .orderByAsc(SysRole::getRoleId));
    }

    public List<SysConfig> listConfigs() {
        return sysConfigMapper.selectList(Wrappers.<SysConfig>lambdaQuery()
                .orderByAsc(SysConfig::getConfigId));
    }

    public List<SysLog> recentLogs(int limit) {
        return sysLogMapper.selectList(Wrappers.<SysLog>lambdaQuery()
                .orderByDesc(SysLog::getLogId)
                .last("LIMIT " + Math.max(1, Math.min(limit, 50))));
    }

    /**
     * 新增后台账号。密码使用 BCrypt 加密，数据库中不保存明文。
     */
    @Transactional(rollbackFor = Exception.class)
    public User createStaff(String username, String realName, Integer userType, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(realName)) {
            throw new BusinessException(400, "账号和姓名不能为空");
        }
        if (userType == null || (userType != 1 && userType != 2)) {
            throw new BusinessException(400, "后台账号类型只能是超级管理员或图书管理员");
        }
        if (!StringUtils.hasText(password) || password.length() < 6) {
            throw new BusinessException(400, "初始密码不能少于 6 位");
        }
        String account = username.trim();
        Long exists = userMapper.selectCount(Wrappers.<User>lambdaQuery()
                .eq(User::getUsername, account));
        if (exists != null && exists > 0) {
            throw new BusinessException(400, "账号已存在");
        }

        User user = new User();
        user.setUsername(account);
        user.setPassword(passwordEncoder.encode(password));
        user.setRealName(realName.trim());
        user.setUserType(userType);
        user.setGender(0);
        user.setCreditScore(100);
        user.setStatus(1);
        userMapper.insert(user);
        return userMapper.selectById(user.getUserId());
    }

    /**
     * 重置后台账号密码为 123456。
     */
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getUserType() == null || user.getUserType() > 2) {
            throw new BusinessException(404, "后台账号不存在");
        }
        User update = new User();
        update.setUserId(userId);
        update.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(update);
    }

    /**
     * 启用/停用后台账号；不允许停用当前登录账号，避免把自己锁在系统外。
     */
    @Transactional(rollbackFor = Exception.class)
    public void toggleStaffStatus(Long userId, Long currentUserId) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getUserType() == null || user.getUserType() > 2) {
            throw new BusinessException(404, "后台账号不存在");
        }
        if (userId.equals(currentUserId)) {
            throw new BusinessException(400, "不能停用当前登录账号");
        }
        User update = new User();
        update.setUserId(userId);
        update.setStatus(user.getStatus() != null && user.getStatus() == 1 ? 0 : 1);
        userMapper.updateById(update);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateConfig(Long configId, String value) {
        SysConfig config = sysConfigMapper.selectById(configId);
        if (config == null) {
            throw new BusinessException(404, "参数不存在");
        }
        if (!StringUtils.hasText(value)) {
            throw new BusinessException(400, "参数值不能为空");
        }
        String trimmed = value.trim();
        if (trimmed.length() > 500) {
            throw new BusinessException(400, "参数值过长");
        }
        // 当前参数都是借阅天数、册数、金额等数值，统一做非负数校验
        if (!trimmed.matches("\\d+(\\.\\d{1,2})?")) {
            throw new BusinessException(400, "参数值必须是非负数字");
        }
        SysConfig update = new SysConfig();
        update.setConfigId(configId);
        update.setConfigValue(trimmed);
        sysConfigMapper.updateById(update);
    }
}
