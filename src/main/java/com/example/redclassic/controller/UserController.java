package com.example.redclassic.controller;

import com.example.redclassic.common.Result;
import com.example.redclassic.dto.LoginDTO;
import com.example.redclassic.service.UserService;
import com.example.redclassic.vo.LoginVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户接口。
 *
 * <p>登录成功后把脱敏后的用户信息写入 HttpSession，后续接口可通过 {@code /api/user/me}
 * 判断当前会话是否仍然有效。课程设计阶段使用 Session 比引入 JWT 更简单，
 * 也便于在 Thymeleaf 页面中直接读取登录状态。</p>
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    /** Session 中保存登录用户的键名 */
    public static final String LOGIN_USER_KEY = "LOGIN_USER";

    private final UserService userService;

    /**
     * 用户登录。
     *
     * <p>请求体示例：</p>
     * <pre>
     * {
     *   "username": "admin",
     *   "password": "123456"
     * }
     * </pre>
     *
     * @param loginDTO 登录参数
     * @param session  当前会话，用于保存登录状态
     * @return 登录用户信息
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO,
                                 HttpServletRequest request,
                                 HttpSession session) {
        LoginVO loginVO = userService.login(loginDTO);

        // 登录成功后更换 SessionId，防止会话固定攻击；再写入登录用户
        request.changeSessionId();
        session.setAttribute(LOGIN_USER_KEY, loginVO);
        session.setMaxInactiveInterval(30 * 60);

        return Result.success("登录成功", loginVO);
    }

    /**
     * 退出登录，销毁当前会话。
     */
    @PostMapping("/logout")
    public Result<Void> logout(HttpSession session) {
        session.invalidate();
        return Result.success("退出登录成功", null);
    }

    /**
     * 获取当前登录用户。
     *
     * <p>前端刷新页面后可调用该接口恢复登录状态；如果 Session 已过期，
     * 返回 401，由前端跳转到登录页。</p>
     */
    @GetMapping("/me")
    public Result<LoginVO> currentUser(HttpSession session) {
        Object value = session.getAttribute(LOGIN_USER_KEY);
        if (value instanceof LoginVO loginVO) {
            return Result.success(loginVO);
        }
        return Result.unauthorized("未登录或登录已过期");
    }
}
