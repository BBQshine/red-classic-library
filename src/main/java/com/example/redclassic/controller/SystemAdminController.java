package com.example.redclassic.controller;

import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.service.SystemAdminService;
import com.example.redclassic.vo.LoginVO;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * 系统管理（仅超级管理员）。
 *
 * <p>集中展示后台账号、角色、系统参数和最近操作日志。图书管理员访问
 * /admin/system 会被 LoginInterceptor 拦截并回到管理看板。</p>
 */
@Controller
@RequestMapping("/admin/system")
@RequiredArgsConstructor
public class SystemAdminController {

    private final SystemAdminService systemAdminService;

    @GetMapping
    public String index(Model model) {
        var staff = systemAdminService.listStaff();
        model.addAttribute("staff", staff);
        model.addAttribute("roles", systemAdminService.listRoles());
        model.addAttribute("configs", systemAdminService.listConfigs());
        model.addAttribute("logs", systemAdminService.recentLogs(10));
        model.addAttribute("adminCount", staff.stream().filter(u -> u.getUserType() == 1).count());
        model.addAttribute("librarianCount", staff.stream().filter(u -> u.getUserType() == 2).count());
        model.addAttribute("activeNav", "system");
        return "admin/system";
    }

    @PostMapping("/users")
    public String createStaff(@RequestParam String username,
                              @RequestParam String realName,
                              @RequestParam Integer userType,
                              @RequestParam String password,
                              RedirectAttributes redirectAttributes) {
        try {
            systemAdminService.createStaff(username, realName, userType, password);
            redirectAttributes.addFlashAttribute("success", "后台账号创建成功");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/system#accounts";
    }

    @PostMapping("/users/{userId}/reset")
    public String resetPassword(@PathVariable Long userId, RedirectAttributes redirectAttributes) {
        try {
            systemAdminService.resetPassword(userId);
            redirectAttributes.addFlashAttribute("success", "密码已重置为 123456");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/system#accounts";
    }

    @PostMapping("/users/{userId}/toggle")
    public String toggleStaff(@PathVariable Long userId, HttpSession session,
                              RedirectAttributes redirectAttributes) {
        try {
            systemAdminService.toggleStaffStatus(userId, currentUserId(session));
            redirectAttributes.addFlashAttribute("success", "账号状态已更新");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/system#accounts";
    }

    @PostMapping("/config/{configId}")
    public String updateConfig(@PathVariable Long configId, @RequestParam String value,
                               RedirectAttributes redirectAttributes) {
        try {
            systemAdminService.updateConfig(configId, value);
            redirectAttributes.addFlashAttribute("success", "系统参数已更新");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/system#configs";
    }

    private Long currentUserId(HttpSession session) {
        Object value = session.getAttribute(UserController.LOGIN_USER_KEY);
        return value instanceof LoginVO loginVO ? loginVO.getUserId() : null;
    }
}
