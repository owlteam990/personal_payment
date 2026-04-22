package com.payment.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 买家创建订单请求
 *
 * @author dev
 * @date 2026-04-22
 */
@Data
public class CreateOrderReq {

    /**
     * 商品 ID
     */
    @NotNull(message = "商品不能为空")
    private Long productId;

    /**
     * 支付方式：1=微信 2=支付宝
     */
    @NotNull(message = "请选择支付方式")
    private Integer payType;

    /**
     * 买家联系方式（邮箱或手机号），用于发货通知
     */
    @NotBlank(message = "联系方式不能为空")
    @Pattern(
        regexp = "^(\\w+([.+-]?\\w+)*@\\w+([.-]?\\w+)*(\\.\\w{2,})+|1[3-9]\\d{9})$",
        message = "请输入有效的邮箱或手机号"
    )
    private String buyerContact;

    /**
     * 买家备注（选填）
     */
    private String buyerRemark;
}
