package com.example.common;

import lombok.Data;
import java.util.HashMap;
import java.util.Map;

/**
 * 通用返回结果类
 */
@Data
public class R<T> {
    private Integer code;
    private String message;
    private T data;
    private Map<String, Object> extra;

    public R() {
        this.code = 200;
        this.message = "success";
    }

    public static <T> R<T> ok() {
        return new R();
    }

    public static <T> R<T> ok(T data) {
        R<T> r = new R();
        r.setData(data);
        return r;
    }

    public static <T> R<T> ok(String message) {
        R<T> r = new R();
        r.setMessage(message);
        return r;
    }

    public static <T> R<T> ok(T data, String message) {
        R<T> r = new R();
        r.setData(data);
        r.setMessage(message);
        return r;
    }

    public static <T> R<T> error(String message) {
        R<T> r = new R();
        r.setCode(500);
        r.setMessage(message);
        return r;
    }

    public static <T> R<T> error(Integer code, String message) {
        R<T> r = new R();
        r.setCode(code);
        r.setMessage(message);
        return r;
    }

    public R<T> put(String key, Object value) {
        if (this.extra == null) {
            this.extra = new HashMap();
        }
        this.extra.put(key, value);
        return this;
    }
}