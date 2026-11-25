package com.learning.common;

import lombok.Getter;

/**
 * 返回状态码枚举
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),
    
    // 认证相关 1xxx
    UNAUTHORIZED(1001, "未登录或登录已过期"),
    TOKEN_INVALID(1002, "Token无效"),
    TOKEN_EXPIRED(1003, "Token已过期"),
    ACCESS_DENIED(1004, "没有访问权限"),
    ACCOUNT_DISABLED(1005, "账号已被禁用"),
    ACCOUNT_LOCKED(1006, "账号已被锁定"),
    USERNAME_OR_PASSWORD_ERROR(1007, "用户名或密码错误"),
    LOGIN_FAILED(1008, "登录失败"),
    
    // 参数校验 2xxx
    PARAM_ERROR(2001, "参数错误"),
    PARAM_IS_NULL(2002, "参数为空"),
    PARAM_TYPE_ERROR(2003, "参数类型错误"),
    
    // 用户相关 3xxx
    USER_NOT_FOUND(3001, "用户不存在"),
    USER_ALREADY_EXISTS(3002, "用户已存在"),
    PASSWORD_ERROR(3003, "密码错误"),
    OLD_PASSWORD_ERROR(3004, "旧密码错误"),
    
    // 业务相关 4xxx
    DATA_NOT_FOUND(4001, "数据不存在"),
    DATA_ALREADY_EXISTS(4002, "数据已存在"),
    OPERATION_FAILED(4003, "操作失败"),
    
    // 文件相关 5xxx
    FILE_NOT_FOUND(5001, "文件不存在"),
    FILE_UPLOAD_ERROR(5002, "文件上传失败"),
    FILE_TYPE_ERROR(5003, "文件类型不支持"),
    FILE_SIZE_EXCEEDED(5004, "文件大小超出限制");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}


