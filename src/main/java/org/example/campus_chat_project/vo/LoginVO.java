package org.example.campus_chat_project.vo;

import lombok.Data;

/**
 * 登录返回VO
 */
@Data
public class LoginVO {
    private Long userId;
    private String username;
    private String nickname;
    private String role;
    /** 登录令牌，后续请求放在 Authorization 头里 */
    private String token;
}