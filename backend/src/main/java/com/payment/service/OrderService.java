package com.payment.service;

import com.payment.dto.req.CreateOrderReq;
import com.payment.dto.resp.CreateOrderResp;
import com.payment.dto.resp.OrderDetailResp;
import com.payment.dto.resp.OrderStatusResp;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 订单服务接口
 *
 * @author dev
 * @date 2026-04-22
 */
public interface OrderService {

    /**
     * 买家创建订单，生成专属支付金额和收款码
     *
     * @param merchantId 商户 ID（来自买家访问的 URL 路径）
     * @param req        下单请求
     * @return 订单信息（含专属金额和收款码）
     */
    CreateOrderResp createOrder(Long merchantId, CreateOrderReq req);

    /**
     * 查询订单当前状态（买家等待页使用）
     *
     * @param orderNo 订单号
     * @return 订单状态
     */
    OrderStatusResp getOrderStatus(String orderNo);

    /**
     * 查询待确认订单（商家管理端首页）
     *
     * @param merchantId 商户 ID，null 表示查全部（仅 Admin 可用）
     * @return 待确认订单列表，按下单时间正序
     */
    List<OrderDetailResp> listPendingOrders(Long merchantId);

    /**
     * 买家提交支付凭证（点击"我已完成付款"），将订单推进到待商家确认状态并发送通知
     *
     * @param orderNo 订单号
     */
    void submitPayment(String orderNo);

    /**
     * 商家确认收款，触发自动发货
     *
     * @param orderNo 订单号
     */
    void confirmOrder(String orderNo);

    /**
     * 商家关闭订单
     *
     * @param orderNo 订单号
     */
    void closeOrder(String orderNo);

    /**
     * 分页查询历史订单（商户只查自己的，Admin 传 null 查全部）
     *
     * @param merchantId 商户 ID（null 表示查全部，仅 Admin 可用）
     * @param status     订单状态（null 表示不过滤）
     * @param pageable   分页参数
     * @return 分页订单数据
     */
    Page<OrderDetailResp> listOrders(Long merchantId, Integer status, Pageable pageable);

    /**
     * 定时扫描并关闭超时订单（由调度任务调用）
     */
    void closeExpiredOrders();

    /**
     * 获取支付页数据（直接访问 payUrl 时补全二维码和金额）
     *
     * @param orderNo 订单号
     * @return 支付页所需数据（含重新生成的二维码）
     */
    CreateOrderResp getPayInfo(String orderNo);
}
