package org.example.campus_chat_project.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 认证拦截器：校验接口身份，放行登录注册
 */
@Slf4j
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String REQUEST_ATTR_USER_ID = "loginUserId";

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        String userIdStr = request.getHeader("X‑User‑Id");
        if (userIdStr == null || userIdStr.isBlank()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("未登录，请先登录");
            return false;
        }
        try {
            Long userId = Long.parseLong(userIdStr);
            // 将登录用户ID存入request，Controller可以直接获取
            request.setAttribute(REQUEST_ATTR_USER_ID, userId);
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("非法用户标识");
            return false;
        }
        return true;
    }
}
