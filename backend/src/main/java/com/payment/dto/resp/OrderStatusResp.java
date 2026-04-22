package com.payment.dto.resp;

import lombok.Data;

/**
 * 订单状态查询响应（买家等待页轮询使用）
 *
 * @author dev
 * @date 2026-04-22
 */
@Data
public class OrderStatusResp {

    /** 订单号 */
    private String orderNo;

    /** 订单状态码 */
    private Integer status;

    /** 状态描述 */
    private String statusDesc;

    /** 发货内容（状态为已完成时返回） */
    private String deliveryContent;
}
