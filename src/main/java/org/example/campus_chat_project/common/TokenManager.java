package org.example.campus_chat_project.common;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 简易 Token 管理器：token -> 用户信息，内存存储
 * 演示项目方案：登录成功生成 token，前端存 localStorage，请求带 Authorization 头
 */
@Slf4j
@Component
public class TokenManager {

    /** token -> 用户信息 */
    private final Map<String, UserInfo> tokenMap = new ConcurrentHashMap<>();

    /** 用户信息快照 */
    @Getter
    public static class UserInfo {
        private final Long userId;
        private final String username;
        private final String role;

        public UserInfo(Long userId, String username, String role) {
            this.userId = userId;
            this.username = username;
            this.role = role;
        }
    }

    /** 生成 token 并绑定用户信息 */
    public String createToken(Long userId, String username, String role) {
        String token = UUID.randomUUID().toString().replace("-", "");
        tokenMap.put(token, new UserInfo(userId, username, role));
        return token;
    }

    /** 根据 token 取用户信息，取不到返回 null */
    public UserInfo getByToken(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        return tokenMap.get(token);
    }

    /** 注销 token（登出用，本项目暂未实现登出） */
    public void removeToken(String token) {
        if (token != null) {
            tokenMap.remove(token);
        }
    }
}