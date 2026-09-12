package org.example.campus_chat_project.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.campus_chat_project.common.Result;
import org.example.campus_chat_project.common.ResultCode;
import org.example.campus_chat_project.common.TokenManager;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * 认证拦截器：校验 Authorization token，放行登录注册、OPTIONS预检
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    /** request attribute 里存当前登录用户的 key */
    public static final String REQUEST_ATTR_USER_ID = "loginUserId";
    public static final String REQUEST_ATTR_USER_ROLE = "loginUserRole";

    /** 自己 new 一个 ObjectMapper 用于拦截器内部序列化，避免和 Spring 主 ObjectMapper 循环依赖 */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final TokenManager tokenManager;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // 放行 OPTIONS 跨域预检
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 白名单：登录/注册接口不走身份校验
        String uri = request.getRequestURI();
        if (uri.contains("/api/auth/login") || uri.contains("/api/auth/register")) {
            return true;
        }

        // 从 Authorization 头读 token
        String token = request.getHeader("Authorization");
        TokenManager.UserInfo user = tokenManager.getByToken(token);
        if (user == null) {
            writeUnauthorized(response, "未登录或登录已过期");
            return false;
        }

        // 塞进 request，供 Controller 读取
        request.setAttribute(REQUEST_ATTR_USER_ID, user.getUserId());
        request.setAttribute(REQUEST_ATTR_USER_ROLE, user.getRole());
        return true;
    }

    /** 统一返回 JSON 格式的 401 */
    private void writeUnauthorized(HttpServletResponse response, String msg) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=utf-8");
        Result<Void> result = Result.error(ResultCode.UNAUTHORIZED.getCode(), msg);
        response.getWriter().write(OBJECT_MAPPER.writeValueAsString(result));
    }
}