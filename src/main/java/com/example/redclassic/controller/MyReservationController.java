package com.example.redclassic.controller;

import com.example.redclassic.service.FineService;
import com.example.redclassic.service.ReservationService;
import com.example.redclassic.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

/**
 * 学生“我的预约”。
 *
 * <p>学生只能查看和取消自己的预约，预约操作由图书详情页的“预约排队”按钮发起。
 * 管理端负责把队首预约标记为待取书，学生到馆后由馆员办理借阅并完成预约。</p>
 */
@Controller
@RequestMapping("/my/reservations")
@RequiredArgsConstructor
public class MyReservationController {

    private final ReservationService reservationService;
    private final FineService fineService;

    @GetMapping
    public String list(HttpSession session, Model model) {
        LoginVO login = loginUser(session);
        model.addAttribute("page", reservationService.pageByReader(login.getUserId(), 1, 20));
        model.addAttribute("unpaidFineCount", fineService.countUnpaid(login.getUserId()));
        model.addAttribute("activeNav", "my-reservations");
        return "my/reservations";
    }

    @PostMapping
    public String reserve(@RequestParam Long bookId, HttpSession session,
                          RedirectAttributes redirectAttributes) {
        LoginVO login = loginUser(session);
        try {
            var reservation = reservationService.reserve(bookId, login.getUserId());
            redirectAttributes.addFlashAttribute("success",
                    "预约成功，当前排在第 " + reservation.getQueueNo() + " 位");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/books/" + bookId;
    }

    @PostMapping("/{reservationId}/cancel")
    public String cancel(@PathVariable Long reservationId, HttpSession session,
                         RedirectAttributes redirectAttributes) {
        LoginVO login = loginUser(session);
        try {
            reservationService.cancel(reservationId, login.getUserId(), login.getUserId());
            redirectAttributes.addFlashAttribute("success", "预约已取消");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/my/reservations";
    }

    private LoginVO loginUser(HttpSession session) {
        Object value = session.getAttribute(UserController.LOGIN_USER_KEY);
        if (value instanceof LoginVO loginVO) {
            return loginVO;
        }
        throw new IllegalStateException("登录状态已失效");
    }
}
