package com.example.redclassic.config;

import com.example.redclassic.common.Result;
import com.example.redclassic.controller.UserController;
import com.example.redclassic.vo.LoginVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * REST 接口鉴权拦截器。
 *
 * <p>页面路径由 {@link LoginInterceptor} 负责，本拦截器专门保护 {@code /api/**}，
 * 避免出现“页面有权限、接口裸奔”的问题。规则如下：</p>
 * <ul>
 *     <li>{@code POST /api/user/login} 公开；</li>
 *     <li>{@code GET /api/books/page}、{@code GET /api/books/{id}} 公开；</li>
 *     <li>其余接口必须登录；</li>
 *     <li>图书新增、修改、删除仅超级管理员和图书管理员可用。</li>
 * </ul>
 *
 * <p>鉴权失败时直接返回 JSON，而不是重定向到登录页，便于接口调用方处理。</p>
 */
@Component
@RequiredArgsConstructor
public class ApiAuthInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws IOException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String method = request.getMethod();

        // 登录接口必须公开，否则无法建立会话
        if ("/api/user/login".equals(path)) {
            return true;
        }

        // 图书查询接口公开，与前台检索保持一致
        if ("GET".equals(method) && (path.equals("/api/books/page")
                || path.matches("/api/books/\\d+"))) {
            return true;
        }

        HttpSession session = request.getSession(false);
        Object value = session == null ? null : session.getAttribute(UserController.LOGIN_USER_KEY);
        if (!(value instanceof LoginVO loginVO)) {
            writeError(response, 401, "未登录或登录已过期");
            return false;
        }

        // 图书写操作只允许超级管理员和图书管理员
        if (path.startsWith("/api/books")
                && !"GET".equals(method)
                && (loginVO.getUserType() == null || loginVO.getUserType() > 2)) {
            writeError(response, 403, "只有超级管理员或图书管理员可以维护图书");
            return false;
        }

        return true;
    }

    private void writeError(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(code);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), Result.error(code, message));
    }
}
