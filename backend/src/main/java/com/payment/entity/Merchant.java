package com.payment.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 商户实体
 *
 * @author dev
 * @date 2026-04-22
 */
@Data
@Entity
@Table(name = "merchants")
public class Merchant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 登录用户名，全局唯一
     */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /**
     * BCrypt 加密后的登录密码
     */
    @Column(nullable = false, length = 100)
    private String password;

    /**
     * 商户展示名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 是否启用：0=禁用 1=启用
     */
    @Column(nullable = false)
    private Integer enabled;

    /**
     * 开放平台 App ID（创建商户时自动生成，全局唯一）
     */
    @Column(name = "app_id", unique = true, length = 32)
    private String appId;

    /**
     * 开放平台 App Secret（用于签名验证，明文存储）
     */
    @Column(name = "app_secret", length = 64)
    private String appSecret;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
