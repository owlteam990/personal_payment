package com.payment.dto.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 创建订单响应（返回给买家前台）
 *
 * @author dev
 * @date 2026-04-22
 */
@Data
public class CreateOrderResp {

    /** 订单号 */
    private String orderNo;

    /** 实际应付金额（含尾差，买家必须按此金额付款） */
    private BigDecimal payAmount;

    /** 支付方式：1=微信 2=支付宝 */
    private Integer payType;

    /**
     * 收款码展示内容
     * 微信：静态图片 URL
     * 支付宝：含金额参数的动态二维码 Base64
     */
    private String qrImageUrl;

    /** 是否为动态二维码（支付宝为 true，微信为 false） */
    private Boolean dynamicQr;

    /** 订单过期时间 */
    private LocalDateTime expiredAt;
}
