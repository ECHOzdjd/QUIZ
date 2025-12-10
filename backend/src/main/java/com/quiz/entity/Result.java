package com.quiz.entity;

import lombok.Data;

/**
 * 统一响应结果类
 */
@Data
public class Result {
    private Integer code; // 1-成功，0-失败
    private String msg;
    private Object data;

    public static Result success() {
        Result result = new Result();
        result.code = 1;
        result.msg = "操作成功";
        return result;
    }

    public static Result success(Object data) {
        Result result = new Result();
        result.code = 1;
        result.msg = "操作成功";
        result.data = data;
        return result;
    }

    public static Result success(String msg) {
        Result result = new Result();
        result.code = 1;
        result.msg = msg;
        return result;
    }

    public static Result error(String msg) {
        Result result = new Result();
        result.code = 0;
        result.msg = msg;
        return result;
    }

    public static Result error() {
        Result result = new Result();
        result.code = 0;
        result.msg = "操作失败";
        return result;
    }
}
