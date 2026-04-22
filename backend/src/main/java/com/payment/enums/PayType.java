package com.payment.enums;

import lombok.Getter;

/**
 * 支付方式枚举
 *
 * @author dev
 * @date 2026-04-22
 */
@Getter
public enum PayType {

    /**
     * 微信支付：展示静态收款码，买家手动输入金额
     */
    WECHAT(1, "微信"),

    /**
     * 支付宝：动态生成含金额参数的收款码，买家扫码自动填入金额
     */
    ALIPAY(2, "支付宝");

    /** 类型码 */
    private final int code;

    /** 类型描述 */
    private final String desc;

    PayType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据类型码获取枚举
     *
     * @param code 类型码
     * @return 对应枚举，不存在时返回 null
     */
    public static PayType fromCode(int code) {
        for (PayType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return null;
    }
}
