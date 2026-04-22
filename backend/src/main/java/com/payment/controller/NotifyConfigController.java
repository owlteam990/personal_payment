package com.payment.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.dto.resp.CommonResp;
import com.payment.entity.NotifyConfig;
import com.payment.notify.FeishuClient;
import com.payment.notify.TelegramClient;
import com.payment.repository.NotifyConfigRepository;
import com.payment.util.MerchantContext;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通知渠道配置接口（飞书 / Telegram）
 *
 * @author dev
 * @date 2026-04-22
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/notify-config")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
public class NotifyConfigController {

    private final NotifyConfigRepository notifyConfigRepository;
    private final OkHttpClient okHttpClient;
    private final ObjectMapper objectMapper;

    /**
     * 查询当前商户的通知配置（返回 feishu 和 telegram 两个渠道）
     *
     * @param merchantId Admin 专用
     * @return 各渠道配置，appSecret / botToken 脱敏返回
     */
    @GetMapping
    @Transactional(readOnly = true)
    public CommonResp<Map<String, Object>> getConfig(
            @RequestParam(required = false) Long merchantId) {
        Long mid = requireMerchantId(merchantId);
        List<NotifyConfig> configs = notifyConfigRepository.findByMerchantId(mid);

        Map<String, Object> result = new HashMap<>();
        result.put("feishu", buildDefault("feishu"));
        result.put("telegram", buildDefault("telegram"));

        for (NotifyConfig cfg : configs) {
            try {
                Map<String, Object> json = objectMapper.readValue(cfg.getConfigJson(),
                        new TypeReference<>() {});
                json.put("enabled", cfg.getEnabled() == 1);
                // 脱敏：隐藏敏感字段
                maskSecret(json, "appSecret");
                maskSecret(json, "botToken");
                result.put(cfg.getChannel(), json);
            } catch (Exception e) {
                log.warn("解析通知配置失败 channel={}", cfg.getChannel(), e);
            }
        }
        return CommonResp.success(result);
    }

    /**
     * 保存飞书通知配置
     *
     * @param req 飞书配置（appId、appSecret、receiveId、enabled、merchantId）
     * @return 操作结果
     */
    @PostMapping("/feishu")
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Void> saveFeishu(@RequestBody FeishuReq req) throws Exception {
        Long mid = requireMerchantId(req.getMerchantId());
        NotifyConfig cfg = notifyConfigRepository
                .findByMerchantIdAndChannel(mid, "feishu")
                .orElseGet(NotifyConfig::new);

        cfg.setMerchantId(mid);
        cfg.setChannel("feishu");
        cfg.setEnabled(req.isEnabled() ? 1 : 0);

        // 若前端未传密钥（脱敏占位符），保留原有值
        String secret = req.getAppSecret();
        if ("******".equals(secret) && cfg.getConfigJson() != null) {
            Map<String, Object> old = objectMapper.readValue(cfg.getConfigJson(),
                    new TypeReference<>() {});
            secret = (String) old.getOrDefault("appSecret", "");
        }

        Map<String, Object> json = Map.of(
                "appId", req.getAppId(),
                "appSecret", secret,
                "receiveId", req.getReceiveId()
        );
        cfg.setConfigJson(objectMapper.writeValueAsString(json));
        notifyConfigRepository.save(cfg);
        return CommonResp.success(null);
    }

    /**
     * 保存 Telegram 通知配置
     *
     * @param req Telegram 配置（botToken、chatId、enabled、merchantId）
     * @return 操作结果
     */
    @PostMapping("/telegram")
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Void> saveTelegram(@RequestBody TelegramReq req) throws Exception {
        Long mid = requireMerchantId(req.getMerchantId());
        NotifyConfig cfg = notifyConfigRepository
                .findByMerchantIdAndChannel(mid, "telegram")
                .orElseGet(NotifyConfig::new);

        cfg.setMerchantId(mid);
        cfg.setChannel("telegram");
        cfg.setEnabled(req.isEnabled() ? 1 : 0);

        // 若前端未传 Token（脱敏占位符），保留原有值
        String token = req.getBotToken();
        if ("******".equals(token) && cfg.getConfigJson() != null) {
            Map<String, Object> old = objectMapper.readValue(cfg.getConfigJson(),
                    new TypeReference<>() {});
            token = (String) old.getOrDefault("botToken", "");
        }

        Map<String, Object> json = Map.of(
                "botToken", token,
                "chatId", req.getChatId()
        );
        cfg.setConfigJson(objectMapper.writeValueAsString(json));
        notifyConfigRepository.save(cfg);
        return CommonResp.success(null);
    }

    /**
     * 发送飞书测试消息
     *
     * @param merchantId Admin 专用
     * @return 操作结果
     */
    @PostMapping("/feishu/test")
    public CommonResp<Void> testFeishu(
            @RequestParam(required = false) Long merchantId) {
        Long mid = requireMerchantId(merchantId);
        NotifyConfig cfg = notifyConfigRepository
                .findByMerchantIdAndChannel(mid, "feishu")
                .orElse(null);
        if (cfg == null) {
            return CommonResp.fail(400, "请先保存飞书配置");
        }
        try {
            Map<String, Object> json = objectMapper.readValue(cfg.getConfigJson(),
                    new TypeReference<>() {});
            String appId = (String) json.get("appId");
            String appSecret = (String) json.get("appSecret");
            String receiveId = (String) json.get("receiveId");

            FeishuClient client = new FeishuClient(okHttpClient, objectMapper);
            String token = client.getTenantAccessToken(appId, appSecret);
            client.sendTextMessage(token, receiveId, "【测试消息】收款系统通知配置成功 ✅");
            return CommonResp.success(null);
        } catch (Exception e) {
            log.error("飞书测试消息发送失败", e);
            return CommonResp.fail(500, "发送失败：" + e.getMessage());
        }
    }

    /**
     * 发送 Telegram 测试消息
     *
     * @param merchantId Admin 专用
     * @return 操作结果
     */
    @PostMapping("/telegram/test")
    public CommonResp<Void> testTelegram(
            @RequestParam(required = false) Long merchantId) {
        Long mid = requireMerchantId(merchantId);
        NotifyConfig cfg = notifyConfigRepository
                .findByMerchantIdAndChannel(mid, "telegram")
                .orElse(null);
        if (cfg == null) {
            return CommonResp.fail(400, "请先保存 Telegram 配置");
        }
        try {
            Map<String, Object> json = objectMapper.readValue(cfg.getConfigJson(),
                    new TypeReference<>() {});
            String botToken = (String) json.get("botToken");
            String chatId = (String) json.get("chatId");

            TelegramClient client = new TelegramClient(okHttpClient, objectMapper);
            client.sendMessage(botToken, chatId, "【测试消息】收款系统通知配置成功 ✅");
            return CommonResp.success(null);
        } catch (Exception e) {
            log.error("Telegram 测试消息发送失败", e);
            return CommonResp.fail(500, "发送失败：" + e.getMessage());
        }
    }

    /** Admin 通过参数传 merchantId，商户从 token 中取 */
    private Long requireMerchantId(Long paramId) {
        if (MerchantContext.isAdmin()) {
            if (paramId == null) {
                throw new IllegalArgumentException("Admin 需传 merchantId 参数");
            }
            return paramId;
        }
        return MerchantContext.requireMerchantId();
    }

    /** 将敏感字段替换为脱敏占位符 */
    private void maskSecret(Map<String, Object> json, String key) {
        if (json.containsKey(key) && json.get(key) != null
                && !json.get(key).toString().isBlank()) {
            json.put(key, "******");
        }
    }

    /** 构造空的默认配置对象 */
    private Map<String, Object> buildDefault(String channel) {
        Map<String, Object> m = new HashMap<>();
        m.put("enabled", false);
        if ("feishu".equals(channel)) {
            m.put("appId", "");
            m.put("appSecret", "");
            m.put("receiveId", "");
        } else {
            m.put("botToken", "");
            m.put("chatId", "");
        }
        return m;
    }

    @Data
    static class FeishuReq {
        private Long merchantId;
        private boolean enabled;
        private String appId;
        private String appSecret;
        private String receiveId;
    }

    @Data
    static class TelegramReq {
        private Long merchantId;
        private boolean enabled;
        private String botToken;
        private String chatId;
    }
}
