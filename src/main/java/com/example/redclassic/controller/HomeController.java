package com.example.redclassic.controller;

import com.example.redclassic.dto.BookQueryDTO;
import com.example.redclassic.service.AnnouncementService;
import com.example.redclassic.service.BookCategoryService;
import com.example.redclassic.service.BookInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 公共页面入口控制器。
 *
 * <p>负责首页和公共导航所需的数据装配。首页展示红色经典推荐、馆藏统计，
 * 让读者在进入检索页之前先看到主题化内容。</p>
 */
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final BookInfoService bookInfoService;
    private final BookCategoryService bookCategoryService;
    private final AnnouncementService announcementService;

    /**
     * 首页：红色经典推荐 + 馆藏概览。
     */
    @GetMapping("/")
    public String index(Model model) {
        BookQueryDTO featuredQuery = new BookQueryDTO();
        featuredQuery.setPageNum(1);
        featuredQuery.setPageSize(6);
        featuredQuery.setIsRedClassic(1);

        model.addAttribute("activeNav", "home");
        model.addAttribute("featuredBooks", bookInfoService.page(featuredQuery).getRecords());
        model.addAttribute("categoryNames", bookCategoryService.nameMap());
        model.addAttribute("totalBooks", bookInfoService.countAll());
        model.addAttribute("redClassicCount", bookInfoService.countRedClassic());
        model.addAttribute("totalCopies", bookInfoService.sumTotalCopies());
        model.addAttribute("availableCopies", bookInfoService.sumAvailableCopies());
        model.addAttribute("announcements", announcementService.latestPublished(3));
        return "index";
    }
}
