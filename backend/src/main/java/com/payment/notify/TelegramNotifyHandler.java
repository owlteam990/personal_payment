package com.payment.notify;

import com.payment.entity.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Telegram Bot 通知处理器
 * 使用 Inline Keyboard，商家可直接在聊天框点击按钮确认收款
 *
 * @author dev
 * @date 2026-04-22
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "notify.telegram.enabled", havingValue = "true")
public class TelegramNotifyHandler implements NotifyChannel {

    // TODO: 注入 Telegram 配置和 OkHttpClient

    /**
     * 发送新订单通知消息（含 Inline Keyboard 操作按钮）
     * 按钮 callback_data 格式：confirm:{orderNo} / close:{orderNo}
     *
     * @param order 订单信息
     * @return Telegram message_id
     */
    @Override
    public String sendNewOrderNotify(Order order) {
        // TODO: 调用 https://api.telegram.org/bot{token}/sendMessage
        log.info("Telegram 通知：新订单 {}, 金额 {}", order.getOrderNo(), order.getPayAmount());
        return null;
    }

    /**
     * 处理 Telegram callback_query 回调
     * 解析 callback_data 中的操作类型和订单号，触发对应业务逻辑
     *
     * @param body Telegram 回调请求体
     */
    public void handleCallback(Map<String, Object> body) {
        // TODO: 解析 callback_query.data，调用 OrderService.confirmOrder / closeOrder
        // 操作完成后调用 answerCallbackQuery 消除按钮 loading 状态
    }

    /**
     * 编辑原消息，将 Inline Keyboard 替换为结果文案
     *
     * @param messageId Telegram message_id
     * @param confirmed true=已确认，false=已关闭
     */
    @Override
    public void updateMessageStatus(String messageId, boolean confirmed) {
        // TODO: 调用 editMessageText API
    }

    /**
     * 发送超时再提醒
     *
     * @param order 订单信息
     */
    @Override
    public void sendTimeoutReminder(Order order) {
        // TODO: 发送文本消息提醒
    }
}
