package com.example.redclassic.controller;

import com.example.redclassic.dto.ProfileDTO;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.service.UserService;
import com.example.redclassic.vo.LoginVO;
import com.example.redclassic.vo.ProfileVO;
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
 * 个人资料与密码修改控制器。
 *
 * <p>仅处理当前登录用户自己的数据，用户 ID 从 Session 获取，不接受前端传入，
 * 防止通过修改请求参数查看或编辑他人资料。</p>
 */
@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;

    /**
     * 打开个人资料页。
     */
    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        LoginVO loginVO = currentUser(session);
        ProfileVO profile = userService.getProfile(loginVO.getUserId());

        model.addAttribute("activeNav", "profile");
        model.addAttribute("profile", profile);
        if (!model.containsAttribute("profileForm")) {
            ProfileDTO form = new ProfileDTO();
            form.setRealName(profile.getRealName());
            form.setGender(profile.getGender() == null ? 0 : profile.getGender());
            form.setCollege(profile.getCollege());
            form.setMajor(profile.getMajor());
            form.setClassName(profile.getClassName());
            form.setPhone(profile.getPhone());
            form.setEmail(profile.getEmail());
            model.addAttribute("profileForm", form);
        }
        return "profile";
    }

    /**
     * 保存个人资料；只允许修改联系方式与学院信息。
     */
    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("profileForm") ProfileDTO profileForm,
                                BindingResult bindingResult,
                                HttpSession session,
                                Model model) {
        LoginVO loginVO = currentUser(session);
        ProfileVO profile = userService.getProfile(loginVO.getUserId());
        model.addAttribute("activeNav", "profile");
        model.addAttribute("profile", profile);

        if (bindingResult.hasErrors()) {
            return "profile";
        }

        userService.updateProfile(loginVO.getUserId(), profileForm);
        // 姓名会显示在导航栏，修改后同步刷新 Session 中的登录信息
        loginVO.setRealName(profileForm.getRealName().trim());
        session.setAttribute(UserController.LOGIN_USER_KEY, loginVO);
        return "redirect:/profile?updated=1";
    }

    /**
     * 修改密码；原密码错误或新密码不合规时回到页面提示。
     */
    @PostMapping("/profile/password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 HttpSession session,
                                 Model model) {
        LoginVO loginVO = currentUser(session);
        if (!newPassword.equals(confirmPassword)) {
            return passwordError(session, model, "两次输入的新密码不一致");
        }
        try {
            userService.changePassword(loginVO.getUserId(), oldPassword, newPassword);
            return "redirect:/profile?passwordChanged=1";
        } catch (BusinessException ex) {
            return passwordError(session, model, ex.getMessage());
        }
    }

    private String passwordError(HttpSession session, Model model, String message) {
        LoginVO loginVO = currentUser(session);
        model.addAttribute("activeNav", "profile");
        model.addAttribute("profile", userService.getProfile(loginVO.getUserId()));
        model.addAttribute("passwordError", message);
        if (!model.containsAttribute("profileForm")) {
            ProfileVO profile = userService.getProfile(loginVO.getUserId());
            ProfileDTO form = new ProfileDTO();
            form.setRealName(profile.getRealName());
            form.setGender(profile.getGender() == null ? 0 : profile.getGender());
            form.setCollege(profile.getCollege());
            form.setMajor(profile.getMajor());
            form.setClassName(profile.getClassName());
            form.setPhone(profile.getPhone());
            form.setEmail(profile.getEmail());
            model.addAttribute("profileForm", form);
        }
        return "profile";
    }

    private LoginVO currentUser(HttpSession session) {
        Object value = session.getAttribute(UserController.LOGIN_USER_KEY);
        if (value instanceof LoginVO loginVO) {
            return loginVO;
        }
        throw new BusinessException(401, "登录已过期，请重新登录");
    }
}
