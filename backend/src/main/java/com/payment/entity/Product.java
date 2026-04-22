package com.payment.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体
 *
 * @author dev
 * @date 2026-04-22
 */
@Data
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 所属商户 ID
     */
    @Column(name = "merchant_id", nullable = false)
    private Long merchantId;

    /**
     * 商品名称
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * 商品描述
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 商品原价
     */
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /**
     * 发货方式
     *
     * @see com.payment.enums.DeliveryType
     * 1=卡密 2=固定内容 3=Webhook 4=手动
     */
    @Column(name = "delivery_type", nullable = false)
    private Integer deliveryType;

    /**
     * 发货配置（JSON）
     * 卡密：{"type":"card"}
     * 固定内容：{"content":"下载链接 xxx"}
     * Webhook：{"url":"https://xxx","secret":"xxx"}
     */
    @Column(name = "delivery_config", columnDefinition = "JSON")
    private String deliveryConfig;

    /**
     * 商品状态：0=下架 1=上架
     */
    @Column(name = "status", nullable = false)
    private Integer status;

    /**
     * 排序权重，数值越大越靠前
     */
    @Column(name = "sort_order")
    private Integer sortOrder;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
