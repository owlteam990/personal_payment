package com.payment.enums;

import lombok.Getter;

/**
 * 发货方式枚举
 *
 * @author dev
 * @date 2026-04-22
 */
@Getter
public enum DeliveryType {

    /**
     * 卡密发货：从预录入卡密库中按序取出一条
     */
    CARD_KEY(1, "卡密发货"),

    /**
     * 固定内容：所有订单发送相同的文本内容（如下载链接）
     */
    FIXED_CONTENT(2, "固定内容"),

    /**
     * Webhook 回调：向指定 URL 发送 POST 请求，由商家服务器自定义发货
     */
    WEBHOOK(3, "Webhook"),

    /**
     * 手动发货：系统通知商家，商家手动处理后标记完成
     */
    MANUAL(4, "手动发货");

    /** 类型码 */
    private final int code;

    /** 类型描述 */
    private final String desc;

    DeliveryType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据类型码获取枚举
     *
     * @param code 类型码
     * @return 对应枚举，不存在时返回 null
     */
    public static DeliveryType fromCode(int code) {
        for (DeliveryType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return null;
    }
}
