package com.example.redclassic.controller;

import com.example.redclassic.entity.Announcement;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.service.AnnouncementService;
import com.example.redclassic.vo.LoginVO;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

/**
 * 公告管理（超级管理员、图书管理员均可访问）。
 */
@Controller
@RequestMapping("/admin/announcements")
@RequiredArgsConstructor
public class AdminAnnouncementController {

    private final AnnouncementService announcementService;

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer type,
                       @RequestParam(required = false) Integer status,
                       @RequestParam(defaultValue = "1") long pageNum,
                       @RequestParam(defaultValue = "10") long pageSize,
                       Model model) {
        model.addAttribute("page", announcementService.page(keyword, type, status, pageNum, pageSize));
        model.addAttribute("keyword", keyword);
        model.addAttribute("type", type);
        model.addAttribute("status", status);
        model.addAttribute("activeNav", "announcements");
        return "admin/announcements";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        Announcement announcement = new Announcement();
        announcement.setType(1);
        announcement.setStatus(1);
        announcement.setPublishTime(LocalDateTime.now().withSecond(0).withNano(0));
        model.addAttribute("announcement", announcement);
        model.addAttribute("formTitle", "新建公告");
        model.addAttribute("formMode", "create");
        model.addAttribute("activeNav", "announcements");
        return "admin/announcement-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model,
                           RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("announcement", announcementService.getById(id));
            model.addAttribute("formTitle", "编辑公告");
            model.addAttribute("formMode", "edit");
            model.addAttribute("activeNav", "announcements");
            return "admin/announcement-form";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/announcements";
        }
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Announcement announcement, HttpSession session,
                       Model model, RedirectAttributes redirectAttributes) {
        try {
            announcementService.save(announcement, currentUserId(session));
            redirectAttributes.addFlashAttribute("success", "公告已保存");
            return "redirect:/admin/announcements";
        } catch (BusinessException ex) {
            model.addAttribute("businessError", ex.getMessage());
            model.addAttribute("formTitle", "新建公告");
            model.addAttribute("formMode", "create");
            model.addAttribute("activeNav", "announcements");
            return "admin/announcement-form";
        }
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id, @ModelAttribute Announcement announcement,
                         HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        try {
            announcementService.update(id, announcement, currentUserId(session));
            redirectAttributes.addFlashAttribute("success", "公告已更新");
            return "redirect:/admin/announcements";
        } catch (BusinessException ex) {
            model.addAttribute("businessError", ex.getMessage());
            model.addAttribute("formTitle", "编辑公告");
            model.addAttribute("formMode", "edit");
            model.addAttribute("activeNav", "announcements");
            return "admin/announcement-form";
        }
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            announcementService.toggleStatus(id);
            redirectAttributes.addFlashAttribute("success", "公告状态已更新");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/announcements";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            announcementService.delete(id);
            redirectAttributes.addFlashAttribute("success", "公告已删除");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/announcements";
    }

    private Long currentUserId(HttpSession session) {
        Object value = session.getAttribute(UserController.LOGIN_USER_KEY);
        return value instanceof LoginVO loginVO ? loginVO.getUserId() : null;
    }
}
