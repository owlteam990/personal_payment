package com.payment.dto.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单详情响应（商家管理端使用）
 *
 * @author dev
 * @date 2026-04-22
 */
@Data
public class OrderDetailResp {

    /** 订单号 */
    private String orderNo;

    /** 商品名称 */
    private String productName;

    /** 实际应付金额 */
    private BigDecimal payAmount;

    /** 支付方式描述 */
    private String payTypeDesc;

    /** 买家联系方式（脱敏） */
    private String buyerContact;

    /** 买家备注 */
    private String buyerRemark;

    /** 订单状态 */
    private Integer status;

    /** 状态描述 */
    private String statusDesc;

    /** 下单时间 */
    private LocalDateTime createdAt;

    /** 订单过期时间 */
    private LocalDateTime expiredAt;

    /** 商家确认时间 */
    private LocalDateTime confirmedAt;
}
