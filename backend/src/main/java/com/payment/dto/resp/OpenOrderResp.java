package com.payment.dto.resp;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 开放 API 创建订单响应
 *
 * @author dev
 * @date 2026-04-22
 */
@Data
public class OpenOrderResp {

    /** 系统订单号 */
    private String tradeNo;

    /** 商户侧订单号 */
    private String outTradeNo;

    /** 实际应付金额（元，含尾差） */
    private String payAmount;

    /** 支付方式：1=微信 2=支付宝 */
    private Integer payType;

    /** 二维码图片（Base64 data URI） */
    private String qrCode;

    /** 买家支付页面链接 */
    private String payUrl;

    /** 订单过期时间 */
    private LocalDateTime expireTime;
}
