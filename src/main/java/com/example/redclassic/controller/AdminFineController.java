package com.example.redclassic.controller;

import com.example.redclassic.dto.FineQueryDTO;
import com.example.redclassic.service.FineService;
import com.example.redclassic.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

/**
 * 罚金管理（超级管理员、图书管理员均可访问）。
 */
@Controller
@RequestMapping("/admin/fines")
@RequiredArgsConstructor
public class AdminFineController {

    private final FineService fineService;

    @GetMapping
    public String list(@ModelAttribute("query") FineQueryDTO query, Model model) {
        model.addAttribute("page", fineService.page(query));
        model.addAttribute("activeNav", "fines");
        return "admin/fines";
    }

    @PostMapping("/{fineId}/pay")
    public String pay(@PathVariable Long fineId, HttpSession session,
                      RedirectAttributes redirectAttributes) {
        try {
            fineService.pay(fineId, currentUserId(session));
            redirectAttributes.addFlashAttribute("success", "罚金已登记为已缴纳");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/fines";
    }

    @PostMapping("/{fineId}/waive")
    public String waive(@PathVariable Long fineId, HttpSession session,
                        RedirectAttributes redirectAttributes) {
        try {
            fineService.waive(fineId, currentUserId(session));
            redirectAttributes.addFlashAttribute("success", "罚金已减免");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/fines";
    }

    private Long currentUserId(HttpSession session) {
        Object value = session.getAttribute(UserController.LOGIN_USER_KEY);
        return value instanceof LoginVO loginVO ? loginVO.getUserId() : null;
    }
}
