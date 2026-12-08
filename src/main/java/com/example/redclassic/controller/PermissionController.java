package com.example.redclassic.controller;

import com.example.redclassic.vo.PermissionItem;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * 权限说明页：把三类角色的权限边界显式展示出来，便于答辩和验收。
 */
@Controller
@RequestMapping("/admin/permissions")
public class PermissionController {

    @GetMapping
    public String index(Model model) {
        List<PermissionItem> matrix = List.of(
                new PermissionItem("首页、馆藏检索、图书详情", "✔ 全部", "✔ 全部", "✔ 全部"),
                new PermissionItem("新增/编辑/删除图书", "✔ 全部", "✔ 馆藏维护", "—"),
                new PermissionItem("图书分类管理", "✔ 全部", "✔ 新增、编辑、停用", "—"),
                new PermissionItem("读者档案管理", "✔ 全部", "✔ 查询、启停、重置密码", "仅本人资料"),
                new PermissionItem("借阅、归还、续借", "✔ 全部", "✔ 办理与审核", "查看本人记录"),
                new PermissionItem("公告与阅读活动", "✔ 发布、编辑、下线", "✔ 发布、编辑", "✔ 浏览"),
                new PermissionItem("统计看板", "✔ 全馆数据", "✔ 馆藏与流通数据", "—"),
                new PermissionItem("系统参数、后台账号、日志", "✔ 全部", "—", "—")
        );
        model.addAttribute("matrix", matrix);
        model.addAttribute("activeNav", "permissions");
        return "admin/permissions";
    }
}
