package com.payment.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 商户通知渠道配置（飞书 / Telegram）
 *
 * @author dev
 * @date 2026-04-22
 */
@Data
@Entity
@Table(name = "notify_configs")
public class NotifyConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 所属商户 ID
     */
    @Column(name = "merchant_id", nullable = false)
    private Long merchantId;

    /**
     * 通知渠道：feishu | telegram
     */
    @Column(name = "channel", nullable = false, length = 20)
    private String channel;

    /**
     * 是否启用：0=关闭 1=启用
     */
    @Column(name = "enabled", nullable = false)
    private Integer enabled;

    /**
     * 渠道配置 JSON
     * feishu:   {"appId":"cli_xxx","appSecret":"xxx","receiveId":"ou_xxx"}
     * telegram: {"botToken":"123:ABC","chatId":"12345"}
     */
    @Column(name = "config_json", nullable = false, columnDefinition = "TEXT")
    private String configJson;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
