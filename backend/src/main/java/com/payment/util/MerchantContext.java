package com.payment.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 从 Spring Security 上下文中获取当前登录商户信息
 * JwtAuthFilter 会将 merchantId 存入 authentication.details
 *
 * @author dev
 * @date 2026-04-22
 */
public class MerchantContext {

    private MerchantContext() {}

    /**
     * 获取当前登录商户 ID，Admin 登录时返回 null
     */
    public static Long getMerchantId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getDetails() instanceof Long) {
            return (Long) auth.getDetails();
        }
        return null;
    }

    /**
     * 判断当前登录用户是否为管理员
     */
    public static boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    /**
     * 获取当前商户 ID，非商户角色时抛出异常
     */
    public static Long requireMerchantId() {
        Long id = getMerchantId();
        if (id == null) {
            throw new IllegalStateException("当前用户不是商户身份");
        }
        return id;
    }
}
