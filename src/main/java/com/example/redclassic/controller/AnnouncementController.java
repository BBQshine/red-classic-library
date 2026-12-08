package com.example.redclassic.controller;

import com.example.redclassic.service.AnnouncementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 前台公告资讯页面。
 */
@Controller
@RequestMapping("/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("announcements", announcementService.latestPublished(10));
        model.addAttribute("activeNav", "announcements");
        return "announcements";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("announcement", announcementService.getById(id));
        model.addAttribute("activeNav", "announcements");
        return "announcement-detail";
    }
}
