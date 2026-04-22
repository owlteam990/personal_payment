package com.payment.notify;

import com.payment.entity.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 飞书通知处理器
 * 使用飞书交互式卡片，商家可直接在聊天框点击按钮确认收款
 *
 * @author dev
 * @date 2026-04-22
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "notify.feishu.enabled", havingValue = "true")
public class FeishuNotifyHandler implements NotifyChannel {

    // TODO: 注入飞书配置和 OkHttpClient

    /**
     * 发送新订单通知卡片
     * 卡片包含订单信息和【确认收款】【关闭订单】两个按钮
     *
     * @param order 订单信息
     * @return 飞书消息 ID
     */
    @Override
    public String sendNewOrderNotify(Order order) {
        // TODO: 构造飞书卡片 JSON，调用 /open-apis/im/v1/messages 发送
        log.info("飞书通知：新订单 {}, 金额 {}", order.getOrderNo(), order.getPayAmount());
        return null;
    }

    /**
     * 处理飞书按钮点击回调
     * 解析 action.value 中的 type（confirm/close）和 orderId，触发对应业务逻辑
     *
     * @param body 飞书回调请求体
     * @return 飞书要求的响应格式（必须返回 {"toast": {...}} 结构）
     */
    public Map<String, Object> handleCallback(Map<String, Object> body) {
        // TODO: 解析回调，调用 OrderService.confirmOrder / closeOrder
        return Map.of("toast", Map.of("type", "success", "content", "操作成功"));
    }

    /**
     * 更新卡片消息状态，将操作按钮替换为结果文案
     *
     * @param messageId 原消息 ID
     * @param confirmed true=已确认收款，false=已关闭
     */
    @Override
    public void updateMessageStatus(String messageId, boolean confirmed) {
        // TODO: 调用飞书 PATCH /open-apis/im/v1/messages/{message_id} 更新卡片内容
    }

    /**
     * 发送超时再提醒
     *
     * @param order 订单信息
     */
    @Override
    public void sendTimeoutReminder(Order order) {
        // TODO: 发送简单文本消息提醒
    }
}
