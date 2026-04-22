package com.payment.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 收款码配置实体
 *
 * @author dev
 * @date 2026-04-22
 */
@Data
@Entity
@Table(name = "payment_codes")
public class PaymentCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 所属商户 ID
     */
    @Column(name = "merchant_id", nullable = false)
    private Long merchantId;

    /**
     * 支付方式
     *
     * @see com.payment.enums.PayType
     * 1=微信 2=支付宝
     */
    @Column(name = "pay_type", nullable = false)
    private Integer payType;

    /**
     * 收款码图片访问 URL（本地存储路径，如 /uploads/payment-codes/xxx.png）
     */
    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;

    /**
     * 解析出的二维码内容
     * 微信：wxp://xxxxx（静态，不含金额）
     * 支付宝：https://qr.alipay.com/xxxxx（可拼接 ?amount=xx）
     */
    @Column(name = "qr_content", nullable = false, length = 500)
    private String qrContent;

    /**
     * 分配权重，数值越大被选中的概率越高，默认 1
     */
    @Column(name = "weight", nullable = false)
    private Integer weight = 1;

    /**
     * 是否启用：0=关闭 1=启用
     */
    @Column(name = "enabled", nullable = false)
    private Integer enabled;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
