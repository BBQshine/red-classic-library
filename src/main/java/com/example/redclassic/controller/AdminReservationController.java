package com.example.redclassic.controller;

import com.example.redclassic.dto.ReservationQueryDTO;
import com.example.redclassic.service.ReservationService;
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
 * 预约管理（超级管理员、图书管理员均可访问）。
 *
 * <p>负责查看预约队列、把队首标记为待取书、完成预约和取消预约。
 * 预约本身由读者在前台提交。</p>
 */
@Controller
@RequestMapping("/admin/reservations")
@RequiredArgsConstructor
public class AdminReservationController {

    private final ReservationService reservationService;

    @GetMapping
    public String list(@ModelAttribute("query") ReservationQueryDTO query, Model model) {
        model.addAttribute("page", reservationService.page(query));
        model.addAttribute("activeNav", "reservations");
        return "admin/reservations";
    }

    @PostMapping("/{reservationId}/ready")
    public String markReady(@PathVariable Long reservationId, HttpSession session,
                            RedirectAttributes redirectAttributes) {
        try {
            reservationService.markReady(reservationId, currentUserId(session));
            redirectAttributes.addFlashAttribute("success", "已标记为待取书，并按保留天数设置失效时间");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/reservations";
    }

    @PostMapping("/{reservationId}/complete")
    public String complete(@PathVariable Long reservationId, HttpSession session,
                           RedirectAttributes redirectAttributes) {
        try {
            reservationService.complete(reservationId, currentUserId(session));
            redirectAttributes.addFlashAttribute("success", "预约已完成");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/reservations";
    }

    @PostMapping("/{reservationId}/cancel")
    public String cancel(@PathVariable Long reservationId, HttpSession session,
                         RedirectAttributes redirectAttributes) {
        try {
            reservationService.cancel(reservationId, null, currentUserId(session));
            redirectAttributes.addFlashAttribute("success", "预约已取消");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/reservations";
    }

    private Long currentUserId(HttpSession session) {
        Object value = session.getAttribute(UserController.LOGIN_USER_KEY);
        return value instanceof LoginVO loginVO ? loginVO.getUserId() : null;
    }
}
