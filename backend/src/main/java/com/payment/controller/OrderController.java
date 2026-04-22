package com.payment.controller;

import com.payment.dto.req.CreateOrderReq;
import com.payment.dto.resp.CommonResp;
import com.payment.dto.resp.CreateOrderResp;
import com.payment.dto.resp.OrderStatusResp;
import com.payment.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 买家订单接口（无需鉴权）
 *
 * @author dev
 * @date 2026-04-22
 */
@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 买家创建订单（路径中携带商户 ID 实现多商户隔离）
     *
     * @param merchantId 商户 ID（来自 URL 路径）
     * @param req        下单请求
     * @return 订单信息（含专属支付金额和收款码）
     */
    @PostMapping("/api/m/{merchantId}/order/create")
    public CommonResp<CreateOrderResp> create(
            @PathVariable Long merchantId,
            @Valid @RequestBody CreateOrderReq req) {
        return CommonResp.success(orderService.createOrder(merchantId, req));
    }

    /**
     * 买家提交支付凭证（点击"我已完成付款"），触发待确认状态和商家通知
     *
     * @param orderNo 订单号
     * @return 操作结果
     */
    @PostMapping("/api/order/{orderNo}/submit")
    public CommonResp<Void> submit(@PathVariable String orderNo) {
        orderService.submitPayment(orderNo);
        return CommonResp.success(null);
    }

    /**
     * 查询订单状态（买家等待页轮询 / WebSocket 降级，全局唯一订单号无需商户 ID）
     *
     * @param orderNo 订单号
     * @return 订单当前状态
     */
    @GetMapping("/api/order/{orderNo}/status")
    public CommonResp<OrderStatusResp> getStatus(@PathVariable String orderNo) {
        return CommonResp.success(orderService.getOrderStatus(orderNo));
    }

    /**
     * 获取支付页数据（直接访问 payUrl 时重新生成二维码和补全金额）
     *
     * @param orderNo 订单号
     * @return 支付页所需数据
     */
    @GetMapping("/api/order/{orderNo}/pay-info")
    public CommonResp<CreateOrderResp> getPayInfo(@PathVariable String orderNo) {
        return CommonResp.success(orderService.getPayInfo(orderNo));
    }
}
