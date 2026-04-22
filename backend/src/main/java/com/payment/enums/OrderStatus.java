package com.payment.enums;

import lombok.Getter;

/**
 * 订单状态枚举
 *
 * @author dev
 * @date 2026-04-22
 */
@Getter
public enum OrderStatus {

    /**
     * 待付款：订单已创建，等待买家扫码付款
     */
    PENDING_PAY(0, "待付款"),

    /**
     * 待确认：买家已标记付款，等待商家在聊天端点击确认
     */
    PENDING_CONFIRM(1, "待确认"),

    /**
     * 已完成：商家已确认收款，系统已自动发货
     */
    COMPLETED(2, "已完成"),

    /**
     * 已关闭：超时未付款或商家主动关闭
     */
    CLOSED(3, "已关闭"),

    /**
     * 超时待处理：商家超时未确认，需人工介入
     */
    TIMEOUT(4, "超时待处理");

    /** 状态码 */
    private final int code;

    /** 状态描述 */
    private final String desc;

    OrderStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 对应枚举，不存在时返回 null
     */
    public static OrderStatus fromCode(int code) {
        for (OrderStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }
}
