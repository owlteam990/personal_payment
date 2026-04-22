package com.payment.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体
 *
 * @author dev
 * @date 2026-04-22
 */
@Data
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 订单号，全局唯一
     */
    @Column(name = "order_no", nullable = false, unique = true, length = 32)
    private String orderNo;

    /**
     * 所属商户 ID
     */
    @Column(name = "merchant_id", nullable = false)
    private Long merchantId;

    /**
     * 关联商品 ID（开放 API 下单时为 null）
     */
    @Column(name = "product_id")
    private Long productId;

    /**
     * 买家联系方式（邮箱或手机号，开放 API 可为空）
     */
    @Column(name = "buyer_contact", length = 100)
    private String buyerContact;

    /**
     * 商品原价
     */
    @Column(name = "origin_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal originAmount;

    /**
     * 实际应付金额（原价 + 尾差，用于唯一识别订单）
     */
    @Column(name = "pay_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal payAmount;

    /**
     * 订单状态
     *
     * @see com.payment.enums.OrderStatus
     * 0=待付款 1=待确认 2=已完成 3=已关闭 4=超时待处理
     */
    @Column(name = "status", nullable = false)
    private Integer status;

    /**
     * 支付方式
     *
     * @see com.payment.enums.PayType
     * 1=微信 2=支付宝
     */
    @Column(name = "pay_type", nullable = false)
    private Integer payType;

    /**
     * 买家备注
     */
    @Column(name = "buyer_remark", length = 200)
    private String buyerRemark;

    /**
     * 发货内容（AES 加密存储，发货后写入）
     */
    @Column(name = "delivery_content", columnDefinition = "TEXT")
    private String deliveryContent;

    /**
     * 聊天通知消息 ID（用于后续更新消息状态）
     */
    @Column(name = "notify_message_id", length = 100)
    private String notifyMessageId;

    /**
     * 商户侧订单号（开放 API 传入，用于对账）
     */
    @Column(name = "out_trade_no", length = 64)
    private String outTradeNo;

    /**
     * 异步回调地址（开放 API 传入，订单状态变更后通知商户）
     */
    @Column(name = "notify_url", length = 500)
    private String notifyUrl;

    /**
     * 订单标题（开放 API 传入的商品名称）
     */
    @Column(name = "subject", length = 200)
    private String subject;

    /**
     * 订单来源：0=买家前台 1=开放 API
     */
    @Column(name = "source", nullable = false)
    private Integer source = 0;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 商家确认收款时间
     */
    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    /**
     * 系统发货完成时间
     */
    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    /**
     * 订单过期时间（超时自动关闭）
     */
    @Column(name = "expired_at", nullable = false)
    private LocalDateTime expiredAt;
}
