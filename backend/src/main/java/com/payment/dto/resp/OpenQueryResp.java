package com.payment.dto.resp;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 开放 API 查询订单响应
 *
 * @author dev
 * @date 2026-04-22
 */
@Data
public class OpenQueryResp {

    /** 系统订单号 */
    private String tradeNo;

    /** 商户侧订单号 */
    private String outTradeNo;

    /** 订单状态：0=待付款 1=待确认 2=已完成 3=已关闭 */
    private Integer status;

    /** 订单状态描述 */
    private String statusDesc;

    /** 实际应付金额（元） */
    private String payAmount;

    /** 支付方式：1=微信 2=支付宝 */
    private Integer payType;

    /** 订单标题 */
    private String subject;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 商家确认收款时间 */
    private LocalDateTime paidAt;
}
