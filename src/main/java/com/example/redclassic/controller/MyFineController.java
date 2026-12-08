package com.example.redclassic.controller;

import com.example.redclassic.service.FineService;
import com.example.redclassic.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

/**
 * 学生“我的罚金”。
 *
 * <p>只展示本人借阅产生的罚金，缴纳与减免由馆员在罚金管理中办理。</p>
 */
@Controller
@RequestMapping("/my/fines")
@RequiredArgsConstructor
public class MyFineController {

    private final FineService fineService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "1") long page,
                       @RequestParam(defaultValue = "10") long size,
                       HttpSession session, Model model) {
        LoginVO login = loginUser(session);
        model.addAttribute("page", fineService.pageByReader(login.getUserId(), page, size));
        model.addAttribute("activeNav", "my-fines");
        return "my/fines";
    }

    private LoginVO loginUser(HttpSession session) {
        Object value = session.getAttribute(UserController.LOGIN_USER_KEY);
        if (value instanceof LoginVO loginVO) {
            return loginVO;
        }
        throw new IllegalStateException("登录状态已失效");
    }
}
