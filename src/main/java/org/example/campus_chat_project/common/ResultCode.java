package org.example.campus_chat_project.common;

import lombok.Getter;

/**
 * 统一状态码枚举
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    INTERNAL_ERROR(500, "服务内部异常"),

    /** 业务失败（通用兜底） */
    FAILED(1000, "操作失败"),
    /** 登录失败 */
    LOGIN_FAILED(1001, "用户名或密码错误"),
    /** 用户名已存在 */
    USERNAME_EXISTS(1002, "该用户名已被注册"),
    /** 文档不存在 */
    DOC_NOT_FOUND(1003, "文档不存在");

    private final Integer code;
    private final String msg;

    ResultCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}