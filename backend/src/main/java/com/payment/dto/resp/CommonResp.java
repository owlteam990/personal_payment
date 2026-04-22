package com.payment.dto.resp;

import lombok.Data;

/**
 * 统一响应体
 *
 * @param <T> 业务数据类型
 * @author dev
 * @date 2026-04-22
 */
@Data
public class CommonResp<T> {

    /** 状态码：0=成功，非 0=失败 */
    private int code;

    /** 提示信息 */
    private String message;

    /** 业务数据 */
    private T data;

    /**
     * 构建成功响应
     *
     * @param data 业务数据
     * @return 成功响应体
     */
    public static <T> CommonResp<T> success(T data) {
        CommonResp<T> resp = new CommonResp<>();
        resp.setCode(0);
        resp.setMessage("success");
        resp.setData(data);
        return resp;
    }

    /**
     * 构建失败响应
     *
     * @param code    错误码
     * @param message 错误信息
     * @return 失败响应体
     */
    public static <T> CommonResp<T> fail(int code, String message) {
        CommonResp<T> resp = new CommonResp<>();
        resp.setCode(code);
        resp.setMessage(message);
        return resp;
    }
}
