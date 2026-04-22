package com.payment.controller;

import com.payment.dto.resp.CommonResp;
import com.payment.entity.Merchant;
import com.payment.repository.MerchantRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.payment.util.MerchantContext;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 管理端商户管理接口（仅 Admin 可调用）
 *
 * @author dev
 * @date 2026-04-22
 */
@RestController
@RequestMapping("/api/admin/merchant")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminMerchantController {

    private final MerchantRepository merchantRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityManager entityManager;

    /**
     * 查询所有商户列表
     *
     * @return 商户列表
     */
    @GetMapping("/list")
    @Transactional(readOnly = true)
    public CommonResp<List<Merchant>> list() {
        List<Merchant> merchants = merchantRepository.findAll();
        // detach 后清除密码字段，防止 Hibernate 脏检查将 null 写回 DB
        merchants.forEach(m -> {
            entityManager.detach(m);
            m.setPassword(null);
        });
        return CommonResp.success(merchants);
    }

    /**
     * 创建或更新商户
     *
     * @param req 商户信息
     * @return 保存后的商户（不含密码）
     */
    @PostMapping("/save")
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Merchant> save(@Valid @RequestBody SaveMerchantReq req) {
        Merchant merchant;

        if (req.getId() != null) {
            // 更新：不修改密码字段
            merchant = merchantRepository.findById(req.getId())
                    .orElseThrow(() -> new IllegalArgumentException("商户不存在"));
        } else {
            // 新建：需要初始密码
            if (req.getPassword() == null || req.getPassword().isBlank()) {
                return CommonResp.fail(400, "新建商户时密码不能为空");
            }
            merchant = new Merchant();
            merchant.setPassword(passwordEncoder.encode(req.getPassword()));
            merchant.setEnabled(1);
            // 新建商户时自动生成 App 密钥
            merchant.setAppId(generateAppId());
            merchant.setAppSecret(generateAppSecret());
        }

        merchant.setUsername(req.getUsername());
        merchant.setName(req.getName());

        Merchant saved = merchantRepository.save(merchant);
        // detach 后再清除密码，防止 Hibernate 脏检查将 null 刷新到 DB
        entityManager.detach(saved);
        saved.setPassword(null);
        return CommonResp.success(saved);
    }

    /**
     * 切换商户启用/禁用状态
     *
     * @param id  商户 ID
     * @param req 启用状态
     * @return 操作结果
     */
    @PostMapping("/{id}/toggle")
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Void> toggle(@PathVariable Long id, @RequestBody ToggleReq req) {
        merchantRepository.findById(id).ifPresent(m -> {
            m.setEnabled(req.getEnabled() ? 1 : 0);
            merchantRepository.save(m);
        });
        return CommonResp.success(null);
    }

    /**
     * 重置商户密码
     *
     * @param id  商户 ID
     * @param req 新密码
     * @return 操作结果
     */
    @PostMapping("/{id}/reset-password")
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Void> resetPassword(@PathVariable Long id, @RequestBody ResetPasswordReq req) {
        merchantRepository.findById(id).ifPresent(m -> {
            m.setPassword(passwordEncoder.encode(req.getPassword()));
            merchantRepository.save(m);
        });
        return CommonResp.success(null);
    }

    /**
     * 查询商户 API 密钥（appId + appSecret）
     *
     * @param id 商户 ID
     * @return 密钥信息
     */
    @GetMapping("/{id}/credentials")
    @PreAuthorize("hasAnyRole('ADMIN', 'MERCHANT')")
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Map<String, String>> getCredentials(@PathVariable Long id) {
        // 商户只能查询自己的密钥
        if (!MerchantContext.isAdmin() && !id.equals(MerchantContext.getMerchantId())) {
            return CommonResp.fail(403, "无权查看其他商户的密钥");
        }

        Merchant merchant = merchantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("商户不存在"));

        // 如果历史商户没有密钥，自动生成
        if (merchant.getAppId() == null) {
            merchant.setAppId(generateAppId());
            merchant.setAppSecret(generateAppSecret());
            merchantRepository.save(merchant);
        }

        return CommonResp.success(Map.of(
                "appId", merchant.getAppId(),
                "appSecret", merchant.getAppSecret()
        ));
    }

    /**
     * 重置商户 App Secret（appId 不变）
     *
     * @param id 商户 ID
     * @return 新密钥信息
     */
    @PostMapping("/{id}/reset-secret")
    @PreAuthorize("hasAnyRole('ADMIN', 'MERCHANT')")
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Map<String, String>> resetSecret(@PathVariable Long id) {
        if (!MerchantContext.isAdmin() && !id.equals(MerchantContext.getMerchantId())) {
            return CommonResp.fail(403, "无权重置其他商户的密钥");
        }
        Merchant merchant = merchantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("商户不存在"));

        if (merchant.getAppId() == null) {
            merchant.setAppId(generateAppId());
        }
        String newSecret = generateAppSecret();
        merchant.setAppSecret(newSecret);
        merchantRepository.save(merchant);

        return CommonResp.success(Map.of(
                "appId", merchant.getAppId(),
                "appSecret", newSecret
        ));
    }

    /** 生成 App ID：APP + 16 位十六进制 */
    private String generateAppId() {
        return "APP" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    /** 生成 App Secret：32 位十六进制 */
    private String generateAppSecret() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    @Data
    static class SaveMerchantReq {
        private Long id;
        @NotBlank(message = "用户名不能为空")
        private String username;
        @NotBlank(message = "商户名称不能为空")
        private String name;
        private String password;
    }

    @Data
    static class ToggleReq {
        private Boolean enabled;
    }

    @Data
    static class ResetPasswordReq {
        @NotBlank(message = "密码不能为空")
        private String password;
    }
}
