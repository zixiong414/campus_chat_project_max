package org.example.campus_chat_project.common;

import lombok.Data;

/**
 * 统一返回结果封装
 */
@Data
public class Result<T> {

    private Integer code;
    private String msg;
    private T data;

    public Result() {
    }

    public Result(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /** 成功（无数据） */
    public static <T> Result<T> success() {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMsg(), null);
    }

    /** 成功（带数据） */
    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMsg(), data);
    }

    /** 成功（自定义提示，无数据） */
    public static <T> Result<T> successMsg(String msg) {
        return new Result<>(ResultCode.SUCCESS.getCode(), msg, null);
    }

    /** 成功（自定义提示 + 数据） */
    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), msg, data);
    }

    /** 失败（默认业务失败码） */
    public static <T> Result<T> error(String msg) {
        return new Result<>(ResultCode.FAILED.getCode(), msg, null);
    }

    /** 失败（自定义状态码 + 提示） */
    public static <T> Result<T> error(Integer code, String msg) {
        return new Result<>(code, msg, null);
    }

    /** 失败（按枚举） */
    public static <T> Result<T> error(ResultCode resultCode) {
        return new Result<>(resultCode.getCode(), resultCode.getMsg(), null);
    }
}