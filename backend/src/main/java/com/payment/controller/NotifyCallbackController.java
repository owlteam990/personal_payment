package com.payment.controller;

import com.payment.dto.resp.CommonResp;
import com.payment.notify.FeishuNotifyHandler;
import com.payment.notify.TelegramNotifyHandler;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

/**
 * 聊天平台回调接口（飞书/Telegram 按钮点击后回调此处）
 *
 * @author dev
 * @date 2026-04-22
 */
@RestController
@RequestMapping("/api/notify")
public class NotifyCallbackController {

    private final Optional<FeishuNotifyHandler> feishuHandler;
    private final Optional<TelegramNotifyHandler> telegramHandler;

    public NotifyCallbackController(Optional<FeishuNotifyHandler> feishuHandler,
                                    Optional<TelegramNotifyHandler> telegramHandler) {
        this.feishuHandler = feishuHandler;
        this.telegramHandler = telegramHandler;
    }

    /**
     * 飞书交互卡片回调
     * 商家点击卡片上的【确认收款】或【关闭订单】按钮后，飞书服务器回调此接口
     *
     * @param body 飞书回调请求体
     * @return 飞书要求的响应格式
     */
    @PostMapping("/feishu/callback")
    public Map<String, Object> feishuCallback(@RequestBody Map<String, Object> body) {
        return feishuHandler
                .map(h -> h.handleCallback(body))
                .orElse(Map.of("msg", "飞书通知未启用"));
    }

    /**
     * Telegram Inline Keyboard 回调
     * 商家点击消息按钮后，Telegram 服务器回调此接口
     *
     * @param body Telegram callback_query 请求体
     * @return 标准响应
     */
    @PostMapping("/telegram/callback")
    public CommonResp<Void> telegramCallback(@RequestBody Map<String, Object> body) {
        telegramHandler.ifPresent(h -> h.handleCallback(body));
        return CommonResp.success(null);
    }
}
