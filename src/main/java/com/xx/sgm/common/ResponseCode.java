package com.xx.sgm.common;

public enum ResponseCode {
    SUCCESS(0, "成功"),
    PARAM_ERROR(4001, "参数校验失败"),
    USERNAME_EXISTS(4002, "用户名已存在"),
    ALREADY_ENROLLED(4003, "已选该班级"),
    NOT_FOUND(4004, "资源不存在"),
    CAPACITY_FULL(4005, "班级容量已满"),
    UNAUTHORIZED(4010, "未认证或令牌失效"),
    FORBIDDEN(4013, "无权限访问"),
    SERVER_ERROR(5000, "服务器内部错误");

    private final int code;
    private final String message;

    ResponseCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
