package com.payment.controller;

import com.payment.dto.resp.CommonResp;
import com.payment.entity.Merchant;
import com.payment.repository.MerchantRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

/**
 * 商家/管理员登录接口
 *
 * @author dev
 * @date 2026-04-22
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MerchantAuthController {

    private final MerchantRepository merchantRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration:2592000}")
    private long expirationSeconds;

    @Value("${admin.username:admin}")
    private String adminUsername;

    @Value("${admin.password}")
    private String adminPasswordHash;

    /**
     * 统一登录接口：先校验 Admin（yml），再校验商户（DB），供管理后台使用
     *
     * @param req 登录请求
     * @return 包含 token、role、displayName 的响应
     */
    @PostMapping("/auth/login")
    public CommonResp<Map<String, Object>> unifiedLogin(@Valid @RequestBody LoginReq req) {
        // 1. 优先校验 Admin 账号（yml 配置）
        if (req.getUsername().equals(adminUsername)
                && passwordEncoder.matches(req.getPassword(), adminPasswordHash)) {
            String token = buildToken(adminUsername, "ADMIN", null);
            return CommonResp.success(Map.of(
                    "token", token,
                    "role", "ADMIN",
                    "displayName", "管理员"
            ));
        }

        // 2. 查商户表
        Merchant merchant = merchantRepository.findByUsername(req.getUsername()).orElse(null);
        if (merchant == null || merchant.getEnabled() != 1
                || !passwordEncoder.matches(req.getPassword(), merchant.getPassword())) {
            return CommonResp.fail(401, "账号或密码错误");
        }

        String token = buildToken(merchant.getUsername(), "MERCHANT", merchant.getId());
        return CommonResp.success(Map.of(
                "token", token,
                "role", "MERCHANT",
                "merchantId", merchant.getId(),
                "displayName", merchant.getName()
        ));
    }

    /**
     * 商户登录：查询 merchants 表，JWT 中携带 merchantId
     *
     * @param req 登录请求
     * @return 包含 token 的响应
     */
    @PostMapping("/merchant/auth/login")
    public CommonResp<Map<String, Object>> merchantLogin(@Valid @RequestBody LoginReq req) {
        Merchant merchant = merchantRepository.findByUsername(req.getUsername())
                .orElse(null);

        if (merchant == null || merchant.getEnabled() != 1
                || !passwordEncoder.matches(req.getPassword(), merchant.getPassword())) {
            return CommonResp.fail(401, "账号或密码错误");
        }

        String token = buildToken(merchant.getUsername(), "MERCHANT", merchant.getId());
        return CommonResp.success(Map.of(
                "token", token,
                "merchantId", merchant.getId(),
                "merchantName", merchant.getName()
        ));
    }

    /**
     * 管理员登录：校验 yml 配置账号，JWT 中 merchantId 为空
     *
     * @param req 登录请求
     * @return 包含 token 的响应
     */
    @PostMapping("/admin/auth/login")
    public CommonResp<Map<String, Object>> adminLogin(@Valid @RequestBody LoginReq req) {
        if (!req.getUsername().equals(adminUsername)
                || !passwordEncoder.matches(req.getPassword(), adminPasswordHash)) {
            return CommonResp.fail(401, "账号或密码错误");
        }

        String token = buildToken(req.getUsername(), "ADMIN", null);
        return CommonResp.success(Map.of("token", token));
    }

    /**
     * 构建 JWT，merchantId 可为 null（Admin 登录时）
     */
    private String buildToken(String username, String role, Long merchantId) {
        var builder = Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationSeconds * 1000))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)));

        if (merchantId != null) {
            builder.claim("merchantId", merchantId);
        }

        return builder.compact();
    }

    @Data
    static class LoginReq {
        @NotBlank(message = "用户名不能为空")
        private String username;
        @NotBlank(message = "密码不能为空")
        private String password;
    }
}
