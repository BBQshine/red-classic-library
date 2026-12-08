package com.example.redclassic.config;

import com.example.redclassic.controller.UserController;
import com.example.redclassic.vo.LoginVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 后台管理登录拦截器。
 *
 * <p>只拦截图书维护和管理看板相关路径，公共的图书检索、详情和首页不受影响。
 * 学生读者可以浏览公共页面，但不能进入新增、修改、删除和后台看板。</p>
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws IOException {
        HttpSession session = request.getSession(false);
        Object value = session == null ? null : session.getAttribute(UserController.LOGIN_USER_KEY);
        if (!(value instanceof LoginVO loginVO)) {
            String target = request.getRequestURI();
            String query = request.getQueryString();
            if (query != null && !query.isBlank()) {
                target = target + "?" + query;
            }
            response.sendRedirect(request.getContextPath() + "/login?redirect="
                    + URLEncoder.encode(target, StandardCharsets.UTF_8));
            return false;
        }

        String path = request.getRequestURI().substring(request.getContextPath().length());

        // “我的借阅”和个人资料只要求登录，三类角色都可以查看自己的记录
        if (path.startsWith("/my/") || path.startsWith("/profile")) {
            return true;
        }

        // 系统参数、后台账号、操作日志只对超级管理员开放
        if (path.startsWith("/admin/system")
                && (loginVO.getUserType() == null || loginVO.getUserType() != 1)) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard?forbidden=admin");
            return false;
        }

        // 1 超级管理员、2 图书管理员可以维护馆藏；3 学生读者只能浏览
        if (loginVO.getUserType() == null || loginVO.getUserType() > 2) {
            response.sendRedirect(request.getContextPath() + "/books?forbidden=1");
            return false;
        }
        return true;
    }
}
