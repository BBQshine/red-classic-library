package com.example.redclassic.controller;

import com.example.redclassic.dto.ReaderQueryDTO;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.service.ReaderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.example.redclassic.vo.LoginVO;
import com.example.redclassic.controller.UserController;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 读者管理（超级管理员、图书管理员均可访问）。
 */
@Controller
@RequestMapping("/admin/readers")
@RequiredArgsConstructor
public class AdminReaderController {

    private final ReaderService readerService;

    @GetMapping
    public String list(@Valid ReaderQueryDTO query, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            query.setPageNum(1);
            query.setPageSize(10);
            model.addAttribute("filterError", bindingResult.getAllErrors().get(0).getDefaultMessage());
        }
        model.addAttribute("page", readerService.page(query));
        model.addAttribute("query", query);
        model.addAttribute("activeNav", "readers");
        return "admin/readers";
    }

    @PostMapping("/{userId}/toggle")
    public String toggle(@PathVariable Long userId, HttpSession session,
                         RedirectAttributes redirectAttributes) {
        try {
            readerService.toggleStatus(userId, currentUserId(session));
            redirectAttributes.addFlashAttribute("success", "读者状态已更新");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/readers";
    }

    @PostMapping("/{userId}/reset-password")
    public String resetPassword(@PathVariable Long userId, HttpSession session,
                                RedirectAttributes redirectAttributes) {
        try {
            readerService.resetPassword(userId, currentUserId(session));
            redirectAttributes.addFlashAttribute("success", "密码已重置为 123456");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/readers";
    }

    private Long currentUserId(HttpSession session) {
        Object value = session.getAttribute(UserController.LOGIN_USER_KEY);
        return value instanceof LoginVO loginVO ? loginVO.getUserId() : null;
    }
}
