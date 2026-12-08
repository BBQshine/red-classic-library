package com.example.redclassic.controller;

import com.example.redclassic.service.BorrowService;
import com.example.redclassic.vo.LoginVO;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 学生读者的“我的借阅”。
 */
@Controller
@RequestMapping("/my/borrows")
@RequiredArgsConstructor
public class MyBorrowController {

    private final BorrowService borrowService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "1") long pageNum,
                       @RequestParam(defaultValue = "10") long pageSize,
                       HttpSession session,
                       Model model) {
        Object value = session.getAttribute(UserController.LOGIN_USER_KEY);
        LoginVO loginVO = value instanceof LoginVO vo ? vo : null;
        if (loginVO == null) {
            return "redirect:/login?redirect=/my/borrows";
        }
        model.addAttribute("page", borrowService.pageByReader(loginVO.getUserId(), pageNum, pageSize));
        model.addAttribute("activeNav", "my-borrows");
        return "my/borrows";
    }
}
