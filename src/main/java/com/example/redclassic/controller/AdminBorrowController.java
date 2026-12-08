package com.example.redclassic.controller;

import com.example.redclassic.dto.BorrowQueryDTO;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.service.BorrowService;
import com.example.redclassic.service.ReaderService;
import com.example.redclassic.vo.LoginVO;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 借阅管理（超级管理员、图书管理员均可访问）。
 */
@Controller
@RequestMapping("/admin/borrows")
@RequiredArgsConstructor
public class AdminBorrowController {

    private final BorrowService borrowService;
    private final ReaderService readerService;

    @GetMapping
    public String list(@Valid BorrowQueryDTO query, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            query.setPageNum(1);
            query.setPageSize(10);
            model.addAttribute("filterError", bindingResult.getAllErrors().get(0).getDefaultMessage());
        }
        model.addAttribute("page", borrowService.page(query));
        model.addAttribute("query", query);
        model.addAttribute("activeNav", "borrows");
        return "admin/borrows";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("students", readerService.listActiveStudents());
        model.addAttribute("copyOptions", borrowService.availableCopyOptions());
        model.addAttribute("activeNav", "borrows");
        return "admin/borrow-form";
    }

    @PostMapping("/save")
    public String save(@RequestParam Long readerId,
                       @RequestParam Long copyId,
                       HttpSession session,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        try {
            borrowService.borrow(readerId, copyId, currentUserId(session));
            redirectAttributes.addFlashAttribute("success", "借阅办理成功");
            return "redirect:/admin/borrows";
        } catch (BusinessException ex) {
            model.addAttribute("businessError", ex.getMessage());
            model.addAttribute("students", readerService.listActiveStudents());
            model.addAttribute("copyOptions", borrowService.availableCopyOptions());
            model.addAttribute("selectedReaderId", readerId);
            model.addAttribute("selectedCopyId", copyId);
            model.addAttribute("activeNav", "borrows");
            return "admin/borrow-form";
        }
    }

    @PostMapping("/{borrowId}/return")
    public String returnBook(@PathVariable Long borrowId, HttpSession session,
                             RedirectAttributes redirectAttributes) {
        try {
            borrowService.returnBook(borrowId, currentUserId(session));
            redirectAttributes.addFlashAttribute("success", "归还成功，副本已恢复在架");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/borrows";
    }

    @PostMapping("/{borrowId}/renew")
    public String renew(@PathVariable Long borrowId, HttpSession session,
                        RedirectAttributes redirectAttributes) {
        try {
            borrowService.renew(borrowId, currentUserId(session));
            redirectAttributes.addFlashAttribute("success", "续借成功");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/borrows";
    }

    private Long currentUserId(HttpSession session) {
        Object value = session.getAttribute(UserController.LOGIN_USER_KEY);
        return value instanceof LoginVO loginVO ? loginVO.getUserId() : null;
    }
}
