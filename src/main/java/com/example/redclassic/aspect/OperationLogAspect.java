package com.example.redclassic.aspect;

import com.example.redclassic.controller.UserController;
import com.example.redclassic.entity.SysLog;
import com.example.redclassic.mapper.SysLogMapper;
import com.example.redclassic.vo.LoginVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 管理端表单操作日志切面。
 *
 * <p>借阅、预约、罚金在 Service 内已有业务日志，本切面只覆盖其余 POST 表单，
 * 避免同一操作重复写两条记录。日志只记录 URI、参数名和值（排除密码类字段）、
 * 操作账号、IP 与成功/失败状态，不记录请求体原文。</p>
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private static final Set<String> SKIP_CONTROLLERS = new HashSet<>(Arrays.asList(
            "AuthController", "UserController", "AdminBorrowController",
            "AdminReservationController", "AdminFineController",
            "MyReservationController", "MyFineController"
    ));

    private static final Set<String> SENSITIVE_KEYS = new HashSet<>(Arrays.asList(
            "password", "oldPassword", "newPassword", "confirmPassword"
    ));

    private final SysLogMapper sysLogMapper;

    @Around("within(com.example.redclassic.controller..*) && @annotation(org.springframework.web.bind.annotation.PostMapping)")
    public Object logPostOperation(ProceedingJoinPoint joinPoint) throws Throwable {
        String controller = joinPoint.getTarget().getClass().getSimpleName();
        if (SKIP_CONTROLLERS.contains(controller)) {
            return joinPoint.proceed();
        }

        HttpServletRequest request = currentRequest();
        String operation = controller + "." + joinPoint.getSignature().getName();
        String method = request == null ? "" : request.getMethod();
        String params = request == null ? "" : summarizeParams(request);
        String ip = request == null ? "" : clientIp(request);
        Long userId = currentUserId(request);
        int status = 1;

        try {
            return joinPoint.proceed();
        } catch (Throwable ex) {
            status = 0;
            throw ex;
        } finally {
            try {
                SysLog sysLog = new SysLog();
                sysLog.setUserId(userId);
                sysLog.setOperation(operation);
                sysLog.setMethod(method);
                sysLog.setParams(params);
                sysLog.setIp(ip);
                sysLog.setStatus(status);
                sysLog.setCreatedAt(LocalDateTime.now());
                sysLogMapper.insert(sysLog);
            } catch (Exception ex) {
                // 日志失败不能影响主业务，只记录到应用日志
                log.warn("写入操作日志失败：{}", ex.getMessage());
            }
        }
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    private Long currentUserId(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        HttpSession session = request.getSession(false);
        Object value = session == null ? null : session.getAttribute(UserController.LOGIN_USER_KEY);
        return value instanceof LoginVO loginVO ? loginVO.getUserId() : null;
    }

    private String summarizeParams(HttpServletRequest request) {
        StringBuilder sb = new StringBuilder();
        request.getParameterMap().forEach((key, values) -> {
            if (SENSITIVE_KEYS.contains(key)) {
                return;
            }
            if (sb.length() > 0) {
                sb.append("&");
            }
            sb.append(key).append("=").append(String.join(",", values));
        });
        if (sb.length() > 300) {
            return sb.substring(0, 300) + "...";
        }
        return sb.toString();
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
