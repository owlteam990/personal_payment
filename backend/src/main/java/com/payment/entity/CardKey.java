package com.payment.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 卡密实体
 *
 * @author dev
 * @date 2026-04-22
 */
@Data
@Entity
@Table(name = "card_keys")
public class CardKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 所属商户 ID
     */
    @Column(name = "merchant_id", nullable = false)
    private Long merchantId;

    /**
     * 关联商品 ID
     */
    @Column(name = "product_id", nullable = false)
    private Long productId;

    /**
     * 卡密内容（AES 加密存储）
     */
    @Column(name = "card_key", nullable = false, columnDefinition = "TEXT")
    private String cardKey;

    /**
     * 卡密状态：0=未使用 1=已使用
     */
    @Column(name = "status", nullable = false)
    private Integer status;

    /**
     * 使用该卡密的订单 ID（状态为已使用时赋值）
     */
    @Column(name = "order_id")
    private Long orderId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 卡密被使用时间
     */
    @Column(name = "used_at")
    private LocalDateTime usedAt;
}
