package com.payment.notify;

import com.payment.entity.Order;

/**
 * 通知渠道接口（飞书、Telegram 等实现此接口）
 *
 * @author dev
 * @date 2026-04-22
 */
public interface NotifyChannel {

    /**
     * 向商家发送新订单通知（含确认/关闭操作按钮）
     *
     * @param order 订单信息
     * @return 平台返回的消息 ID（用于后续更新消息状态）
     */
    String sendNewOrderNotify(Order order);

    /**
     * 更新通知消息状态（订单确认/关闭后调用，将按钮替换为结果文案）
     *
     * @param messageId 原消息 ID
     * @param confirmed true=已确认收款，false=已关闭订单
     */
    void updateMessageStatus(String messageId, boolean confirmed);

    /**
     * 发送超时再提醒
     *
     * @param order 订单信息
     */
    void sendTimeoutReminder(Order order);
}
