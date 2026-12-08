package com.example.redclassic.controller;

import com.example.redclassic.service.BookCategoryService;
import com.example.redclassic.service.BookInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 管理后台页面控制器。
 *
 * <p>当前提供馆藏概览看板，后续可扩展借阅统计、读者管理、专题运营等页面。</p>
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final BookInfoService bookInfoService;
    private final BookCategoryService bookCategoryService;

    /**
     * 管理看板：馆藏总量、红色经典占比、可借册数、最近入库图书。
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long totalBooks = bookInfoService.countAll();
        long redClassicCount = bookInfoService.countRedClassic();
        long totalCopies = bookInfoService.sumTotalCopies();
        long availableCopies = bookInfoService.sumAvailableCopies();

        double redRatio = totalBooks == 0
                ? 0
                : Math.round(redClassicCount * 1000.0 / totalBooks) / 10.0;

        model.addAttribute("activeNav", "dashboard");
        model.addAttribute("totalBooks", totalBooks);
        model.addAttribute("redClassicCount", redClassicCount);
        model.addAttribute("totalCopies", totalCopies);
        model.addAttribute("availableCopies", availableCopies);
        model.addAttribute("redRatio", redRatio);
        model.addAttribute("recentBooks", bookInfoService.recent(5));
        model.addAttribute("categoryNames", bookCategoryService.nameMap());
        return "admin/dashboard";
    }
}
