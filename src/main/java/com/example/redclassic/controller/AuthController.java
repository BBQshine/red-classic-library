package com.example.redclassic.controller;

import com.example.redclassic.dto.LoginDTO;
import com.example.redclassic.dto.RegisterDTO;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.service.UserService;
import com.example.redclassic.vo.LoginVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 页面登录控制器。
 *
 * <p>与 {@link UserController} 的 REST 登录接口并存：REST 接口供前后端分离或接口测试使用，
 * 本控制器负责 Thymeleaf 登录页的表单提交和页面跳转。</p>
 */
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * 打开登录页；已登录用户直接进入对应首页。
     */
    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String redirect,
                            HttpSession session,
                            Model model) {
        Object current = session.getAttribute(UserController.LOGIN_USER_KEY);
        if (current instanceof LoginVO loginVO) {
            return "redirect:" + homeFor(loginVO);
        }
        model.addAttribute("redirect", redirect == null ? "" : redirect);
        return "login";
    }

    /**
     * 打开读者注册页；已登录用户直接进入对应首页。
     */
    @GetMapping("/register")
    public String registerPage(HttpSession session, Model model) {
        Object current = session.getAttribute(UserController.LOGIN_USER_KEY);
        if (current instanceof LoginVO loginVO) {
            return "redirect:" + homeFor(loginVO);
        }
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new RegisterDTO());
        }
        return "register";
    }

    /**
     * 处理读者注册。
     *
     * <p>先执行 Jakarta Validation，再检查两次密码是否一致。注册成功即写入 Session，
     * 读者无需再次输入账号密码即可进入检索页。</p>
     */
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerForm") RegisterDTO registerForm,
                           BindingResult bindingResult,
                           HttpServletRequest request,
                           HttpSession session,
                           Model model) {
        if (registerForm.getPassword() != null
                && registerForm.getConfirmPassword() != null
                && !registerForm.getPassword().equals(registerForm.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "两次输入的密码不一致");
        }
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            LoginVO loginVO = userService.register(registerForm);
            // 注册即登录也要更换 SessionId，避免会话固定攻击
            request.changeSessionId();
            session.setAttribute(UserController.LOGIN_USER_KEY, loginVO);
            session.setMaxInactiveInterval(30 * 60);
            return "redirect:/books?registered=1";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "register";
        }
    }

    /**
     * 处理登录表单。
     *
     * <p>登录成功后按角色跳转：管理员/馆员进入管理看板，学生进入图书检索页。
     * 如果登录前访问了受保护页面，则优先回到该页面。</p>
     */
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        @RequestParam(required = false) String redirect,
                        HttpServletRequest request,
                        HttpSession session,
                        Model model) {
        try {
            LoginDTO loginDTO = new LoginDTO();
            loginDTO.setUsername(username);
            loginDTO.setPassword(password);

            LoginVO loginVO = userService.login(loginDTO);
            // 登录成功后更换 SessionId，防止会话固定攻击
            request.changeSessionId();
            session.setAttribute(UserController.LOGIN_USER_KEY, loginVO);
            session.setMaxInactiveInterval(30 * 60);

            return "redirect:" + safeRedirect(redirect, loginVO);
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("username", username);
            model.addAttribute("redirect", redirect == null ? "" : redirect);
            return "login";
        }
    }

    /**
     * 退出登录并回到登录页。
     */
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout";
    }

    /**
     * 只允许跳转到本站路径，避免开放重定向漏洞。
     */
    private String safeRedirect(String redirect, LoginVO loginVO) {
        if (redirect != null
                && redirect.startsWith("/")
                && !redirect.startsWith("//")
                && !redirect.startsWith("/login")) {
            return redirect;
        }
        return homeFor(loginVO);
    }

    /**
     * 按角色返回默认首页。
     */
    private String homeFor(LoginVO loginVO) {
        Integer userType = loginVO.getUserType();
        if (userType != null && userType <= 2) {
            return "/admin/dashboard";
        }
        return "/books";
    }
}
