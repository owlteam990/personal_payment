package com.payment.service;

import com.payment.dto.req.OpenCreateOrderReq;
import com.payment.dto.resp.OpenOrderResp;
import com.payment.dto.resp.OpenQueryResp;
import com.payment.entity.Order;

/**
 * 开放 API 服务接口
 *
 * @author dev
 * @date 2026-04-22
 */
public interface OpenApiService {

    /**
     * 创建支付订单
     *
     * @param req 创建订单请求
     * @return 订单信息（含二维码）
     */
    OpenOrderResp createOrder(OpenCreateOrderReq req);

    /**
     * 查询订单状态
     *
     * @param appId      商户 App ID
     * @param tradeNo    系统订单号（与 outTradeNo 二选一）
     * @param outTradeNo 商户侧订单号（与 tradeNo 二选一）
     * @return 订单状态详情
     */
    OpenQueryResp queryOrder(String appId, String tradeNo, String outTradeNo);

    /**
     * 向商户 notifyUrl 发送异步回调通知（在事务提交后调用）
     *
     * @param order 已更新状态的订单
     */
    void sendNotifyAsync(Order order);
}
