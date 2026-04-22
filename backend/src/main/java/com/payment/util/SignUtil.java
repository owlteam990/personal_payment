package com.payment.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import java.util.TreeMap;

/**
 * 开放 API 签名工具
 * 算法：所有非空参数（除 sign）按 key 字典序排序，拼接 key=value&key=value&key={appSecret}，MD5 hex 小写
 *
 * @author dev
 * @date 2026-04-22
 */
public final class SignUtil {

    private SignUtil() {}

    /**
     * 生成签名
     *
     * @param params    请求参数 Map（不含 sign）
     * @param appSecret 商户 App Secret
     * @return MD5 签名（小写十六进制）
     */
    public static String sign(Map<String, String> params, String appSecret) {
        // 1. 按 key 字典序排列，过滤空值
        TreeMap<String, String> sorted = new TreeMap<>();
        params.forEach((k, v) -> {
            if (v != null && !v.isEmpty()) {
                sorted.put(k, v);
            }
        });

        // 2. 拼接 key=value&...
        StringBuilder sb = new StringBuilder();
        sorted.forEach((k, v) -> {
            if (sb.length() > 0) {
                sb.append('&');
            }
            sb.append(k).append('=').append(v);
        });

        // 3. 末尾追加 &key={appSecret}
        sb.append("&key=").append(appSecret);

        // 4. MD5 小写
        return md5Hex(sb.toString());
    }

    /**
     * 验证签名
     *
     * @param params    请求参数 Map（不含 sign）
     * @param sign      待验证的签名
     * @param appSecret 商户 App Secret
     * @return true=签名合法
     */
    public static boolean verify(Map<String, String> params, String sign, String appSecret) {
        if (sign == null || sign.isEmpty()) {
            return false;
        }
        return sign.equalsIgnoreCase(SignUtil.sign(params, appSecret));
    }

    /** MD5 转小写十六进制 */
    private static String md5Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException("MD5 计算失败", e);
        }
    }
}
