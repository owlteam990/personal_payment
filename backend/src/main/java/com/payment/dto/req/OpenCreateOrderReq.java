package com.payment.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 开放 API 创建订单请求
 *
 * @author dev
 * @date 2026-04-22
 */
@Data
public class OpenCreateOrderReq {

    /** 商户 App ID */
    @NotBlank(message = "appId 不能为空")
    private String appId;

    /** 毫秒时间戳（与服务器时差不超过 5 分钟） */
    @NotBlank(message = "timestamp 不能为空")
    private String timestamp;

    /** 随机字符串（防重放，建议 UUID 去连字符） */
    @NotBlank(message = "nonce 不能为空")
    private String nonce;

    /** 请求签名 */
    @NotBlank(message = "sign 不能为空")
    private String sign;

    /** 商户侧唯一订单号 */
    @NotBlank(message = "outTradeNo 不能为空")
    private String outTradeNo;

    /** 订单金额（元，如 "9.90"） */
    @NotBlank(message = "amount 不能为空")
    private String amount;

    /** 支付方式：1=微信 2=支付宝 */
    @NotNull(message = "payType 不能为空")
    private Integer payType;

    /** 商品名称 */
    @NotBlank(message = "subject 不能为空")
    private String subject;

    /** 异步回调地址 */
    @NotBlank(message = "notifyUrl 不能为空")
    private String notifyUrl;

    /** 买家联系方式（可选） */
    private String buyerContact;
}
