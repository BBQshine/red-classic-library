package com.example.redclassic.controller;

import com.example.redclassic.common.PageResult;
import com.example.redclassic.dto.BookQueryDTO;
import com.example.redclassic.entity.BookInfo;
import com.example.redclassic.entity.Reservation;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.service.BookCategoryService;
import com.example.redclassic.service.BookInfoService;
import com.example.redclassic.service.ReservationService;
import com.example.redclassic.vo.LoginVO;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 图书 Thymeleaf 页面控制器。
 *
 * <p>公共页面包括图书列表和详情；新增、编辑、删除需要管理员或馆员登录，
 * 由 {@code LoginInterceptor} 统一拦截。</p>
 */
@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookPageController {

    private final BookInfoService bookInfoService;
    private final BookCategoryService bookCategoryService;
    private final ReservationService reservationService;

    /**
     * 图书检索页：支持书名/作者模糊查询、分类筛选和红色经典筛选。
     */
    @GetMapping
    public String list(@Valid BookQueryDTO query,
                       BindingResult bindingResult,
                       HttpSession session,
                       Model model) {
        if (bindingResult.hasErrors()) {
            // 页面场景不直接返回 400，而是重置分页参数后继续渲染列表
            query.setPageNum(1);
            query.setPageSize(10);
            model.addAttribute("filterError",
                    bindingResult.getAllErrors().get(0).getDefaultMessage());
        }

        PageResult<BookInfo> page = bookInfoService.page(query);
        model.addAttribute("page", page);
        model.addAttribute("query", query);
        model.addAttribute("categories", bookCategoryService.listEnabled());
        model.addAttribute("categoryNames", bookCategoryService.nameMap());
        model.addAttribute("activeNav", "books");
        model.addAttribute("reservedBookIds", reservedBookIds(session, page));
        return "books/list";
    }

    /**
     * 图书详情页。
     */
    @GetMapping("/{bookId}")
    public String detail(@PathVariable Long bookId,
                         HttpSession session,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        try {
            BookInfo book = bookInfoService.getById(bookId);
            model.addAttribute("book", book);
            model.addAttribute("categoryName", categoryName(book.getCategoryId()));
            Object login = session.getAttribute(UserController.LOGIN_USER_KEY);
            if (login instanceof LoginVO loginVO && loginVO.getUserType() != null && loginVO.getUserType() == 3) {
                model.addAttribute("activeReservation",
                        reservationService.findActive(loginVO.getUserId(), bookId));
            }
            model.addAttribute("activeNav", "books");
            return "books/detail";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/books";
        }
    }

    /**
     * 从检索结果直接预约图书：只允许学生读者，且该书当前无可借副本。
     */
    @PostMapping("/{bookId}/reserve")
    public String reserve(@PathVariable Long bookId,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        Object login = session.getAttribute(UserController.LOGIN_USER_KEY);
        if (!(login instanceof LoginVO loginVO) || loginVO.getUserType() == null) {
            redirectAttributes.addFlashAttribute("error", "请先登录后再预约");
            return "redirect:/login?redirect=/books/" + bookId;
        }
        if (loginVO.getUserType() != 3) {
            redirectAttributes.addFlashAttribute("error", "只有学生读者可以预约图书");
            return "redirect:/books/" + bookId;
        }
        try {
            Reservation reservation = reservationService.reserve(bookId, loginVO.getUserId());
            redirectAttributes.addFlashAttribute("success",
                    "预约成功，当前排队号为 #" + reservation.getQueueNo());
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/books/" + bookId;
    }

    /**
     * 当前页中已被当前学生预约的图书 ID，用于列表页显示“已预约”。
     */
    private Set<Long> reservedBookIds(HttpSession session, PageResult<BookInfo> page) {
        Set<Long> bookIds = new HashSet<>();
        Object login = session.getAttribute(UserController.LOGIN_USER_KEY);
        if (!(login instanceof LoginVO loginVO) || loginVO.getUserType() == null
                || loginVO.getUserType() != 3) {
            return bookIds;
        }
        for (BookInfo book : page.getRecords()) {
            if (reservationService.findActive(loginVO.getUserId(), book.getBookId()) != null) {
                bookIds.add(book.getBookId());
            }
        }
        return bookIds;
    }

    /**
     * 新增图书表单。
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        BookInfo book = new BookInfo();
        book.setStatus(1);
        book.setIsRedClassic(0);
        book.setTotalCopies(1);
        book.setAvailableCopies(1);
        model.addAttribute("book", book);
        prepareForm(model, "新增图书", "create");
        return "books/form";
    }

    /**
     * 编辑图书表单。
     */
    @GetMapping("/{bookId}/edit")
    public String editForm(@PathVariable Long bookId,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        try {
            BookInfo book = bookInfoService.getById(bookId);
            model.addAttribute("book", book);
            prepareForm(model, "编辑图书", "edit");
            return "books/form";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/books";
        }
    }

    /**
     * 保存新增图书。
     */
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("book") BookInfo book,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareForm(model, "新增图书", "create");
            return "books/form";
        }
        try {
            BookInfo created = bookInfoService.create(book);
            redirectAttributes.addFlashAttribute("success", "图书《" + created.getTitle() + "》新增成功");
            return "redirect:/books/" + created.getBookId();
        } catch (BusinessException ex) {
            model.addAttribute("businessError", ex.getMessage());
            prepareForm(model, "新增图书", "create");
            return "books/form";
        }
    }

    /**
     * 保存编辑结果。
     */
    @PostMapping("/{bookId}/update")
    public String update(@PathVariable Long bookId,
                         @Valid @ModelAttribute("book") BookInfo book,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareForm(model, "编辑图书", "edit");
            return "books/form";
        }
        try {
            bookInfoService.update(bookId, book);
            redirectAttributes.addFlashAttribute("success", "图书信息修改成功");
            return "redirect:/books/" + bookId;
        } catch (BusinessException ex) {
            model.addAttribute("businessError", ex.getMessage());
            prepareForm(model, "编辑图书", "edit");
            return "books/form";
        }
    }

    /**
     * 删除图书后回到列表页。
     */
    @PostMapping("/{bookId}/delete")
    public String delete(@PathVariable Long bookId,
                         RedirectAttributes redirectAttributes) {
        try {
            bookInfoService.delete(bookId);
            redirectAttributes.addFlashAttribute("success", "图书已删除");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/books";
    }

    /**
     * 表单页公共数据。
     */
    private void prepareForm(Model model, String title, String mode) {
        model.addAttribute("formTitle", title);
        model.addAttribute("formMode", mode);
        model.addAttribute("categories", bookCategoryService.listEnabled());
        model.addAttribute("activeNav", "books");
    }

    /**
     * 分类 ID 转名称，找不到时返回“未分类”。
     */
    private String categoryName(Long categoryId) {
        Map<Long, String> names = bookCategoryService.nameMap();
        return names.getOrDefault(categoryId, "未分类");
    }
}
