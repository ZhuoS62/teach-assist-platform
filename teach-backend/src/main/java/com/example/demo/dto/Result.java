package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Result<T> {

    private int code;
    private String message;
    private T data;
    private long timestamp;

    public Result() {
    }

    public Result(int code, String message, T data, long timestamp) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = timestamp;
    }

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public static <T> Result<T> ok() {
        return new Result<>(200, "操作成功", null, System.currentTimeMillis());
    }

    public static <T> Result<T> ok(T data) {
        return new Result<>(200, "操作成功", data, System.currentTimeMillis());
    }

    public static <T> Result<T> ok(String message, T data) {
        return new Result<>(200, message, data, System.currentTimeMillis());
    }

    @SuppressWarnings("unchecked")
    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, (T) null, System.currentTimeMillis());
    }

    @SuppressWarnings("unchecked")
    public static <T> Result<T> fail(String message) {
        return new Result<>(400, message, (T) null, System.currentTimeMillis());
    }

    @SuppressWarnings("unchecked")
    public static <T> Result<T> unauthorized() {
        return new Result<>(401, "未登录或登录已过期", (T) null, System.currentTimeMillis());
    }

    @SuppressWarnings("unchecked")
    public static <T> Result<T> forbidden() {
        return new Result<>(403, "无权限访问", (T) null, System.currentTimeMillis());
    }

    @SuppressWarnings("unchecked")
    public static <T> Result<T> notFound() {
        return new Result<>(404, "资源不存在", (T) null, System.currentTimeMillis());
    }

    @SuppressWarnings("unchecked")
    public static <T> Result<T> error() {
        return new Result<>(500, "服务器内部错误", (T) null, System.currentTimeMillis());
    }
}
