package com.example.redclassic.controller;

import com.example.redclassic.entity.BookCategory;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.service.BookCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * 图书分类管理（超级管理员、图书管理员均可访问）。
 */
@Controller
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final BookCategoryService bookCategoryService;

    public record CategoryRow(BookCategory category, long bookCount) {
    }

    @GetMapping
    public String list(Model model) {
        List<CategoryRow> rows = bookCategoryService.listAll().stream()
                .map(category -> new CategoryRow(category, bookCategoryService.countBooks(category.getCategoryId())))
                .toList();
        model.addAttribute("rows", rows);
        model.addAttribute("activeNav", "categories");
        return "admin/categories";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        BookCategory category = new BookCategory();
        category.setStatus(1);
        category.setSortNo(0);
        model.addAttribute("category", category);
        model.addAttribute("formTitle", "新增分类");
        model.addAttribute("formMode", "create");
        model.addAttribute("activeNav", "categories");
        return "admin/category-form";
    }

    @GetMapping("/{categoryId}/edit")
    public String editForm(@PathVariable Long categoryId, Model model,
                           RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("category", bookCategoryService.getById(categoryId));
            model.addAttribute("formTitle", "编辑分类");
            model.addAttribute("formMode", "edit");
            model.addAttribute("activeNav", "categories");
            return "admin/category-form";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/categories";
        }
    }

    @PostMapping("/save")
    public String save(@ModelAttribute BookCategory category, Model model,
                       RedirectAttributes redirectAttributes) {
        try {
            bookCategoryService.create(category);
            redirectAttributes.addFlashAttribute("success", "分类新增成功");
            return "redirect:/admin/categories";
        } catch (BusinessException ex) {
            model.addAttribute("businessError", ex.getMessage());
            model.addAttribute("formTitle", "新增分类");
            model.addAttribute("formMode", "create");
            model.addAttribute("activeNav", "categories");
            return "admin/category-form";
        }
    }

    @PostMapping("/{categoryId}/update")
    public String update(@PathVariable Long categoryId, @ModelAttribute BookCategory category,
                         Model model, RedirectAttributes redirectAttributes) {
        try {
            bookCategoryService.update(categoryId, category);
            redirectAttributes.addFlashAttribute("success", "分类修改成功");
            return "redirect:/admin/categories";
        } catch (BusinessException ex) {
            model.addAttribute("businessError", ex.getMessage());
            model.addAttribute("formTitle", "编辑分类");
            model.addAttribute("formMode", "edit");
            model.addAttribute("activeNav", "categories");
            return "admin/category-form";
        }
    }

    @PostMapping("/{categoryId}/delete")
    public String delete(@PathVariable Long categoryId, RedirectAttributes redirectAttributes) {
        try {
            bookCategoryService.delete(categoryId);
            redirectAttributes.addFlashAttribute("success", "分类已删除");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/categories";
    }
}
