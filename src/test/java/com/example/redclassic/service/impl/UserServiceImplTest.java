package com.example.redclassic.service.impl;

import com.example.redclassic.entity.User;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.mapper.SysRoleMapper;
import com.example.redclassic.mapper.SysUserRoleMapper;
import com.example.redclassic.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;
    @Mock
    private SysRoleMapper sysRoleMapper;
    @Mock
    private SysUserRoleMapper sysUserRoleMapper;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void wrongPasswordIsRejectedWithGenericMessage() {
        User user = new User();
        user.setUserId(1L);
        user.setUsername("admin");
        user.setPassword("$2a$10$hash");
        user.setStatus(1);

        when(userMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches("wrong", "$2a$10$hash")).thenReturn(false);

        assertThatThrownBy(() -> userService.login(loginDTO("admin", "wrong")))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户名或密码错误");
    }

    private com.example.redclassic.dto.LoginDTO loginDTO(String username, String password) {
        com.example.redclassic.dto.LoginDTO dto = new com.example.redclassic.dto.LoginDTO();
        dto.setUsername(username);
        dto.setPassword(password);
        return dto;
    }
}
