package com.payment.notify;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.IOException;
import java.util.Map;

/**
 * Telegram Bot HTTP 客户端工具（无状态，按需传入配置）
 *
 * @author dev
 * @date 2026-04-22
 */
@Slf4j
public class TelegramClient {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient http;
    private final ObjectMapper mapper;

    public TelegramClient(OkHttpClient http, ObjectMapper mapper) {
        this.http = http;
        this.mapper = mapper;
    }

    /**
     * 发送文本消息
     *
     * @param botToken Bot Token
     * @param chatId   目标 chat_id
     * @param text     消息文本（支持 HTML）
     * @return Telegram message_id
     */
    public String sendMessage(String botToken, String chatId, String text) throws IOException {
        String body = mapper.writeValueAsString(Map.of(
                "chat_id", chatId,
                "text", text,
                "parse_mode", "HTML"
        ));
        Request req = new Request.Builder()
                .url("https://api.telegram.org/bot" + botToken + "/sendMessage")
                .post(RequestBody.create(body, JSON))
                .build();
        try (Response resp = http.newCall(req).execute()) {
            JsonNode node = mapper.readTree(resp.body().string());
            if (!node.path("ok").asBoolean()) {
                throw new RuntimeException("Telegram 发送失败：" + node.path("description").asText());
            }
            return String.valueOf(node.path("result").path("message_id").asLong());
        }
    }

    /**
     * 发送新订单通知（含确认/关闭 Inline Keyboard）
     *
     * @param botToken Bot Token
     * @param chatId   chat_id
     * @param orderNo  订单号
     * @param amount   支付金额
     * @param contact  买家联系方式（已脱敏）
     * @param remark   买家备注
     * @return message_id
     */
    public String sendOrderMessage(String botToken, String chatId,
                                   String orderNo, String amount,
                                   String contact, String remark) throws IOException {
        String text = "<b>💰 新收款通知</b>\n\n"
                + "订单号：<code>" + orderNo + "</code>\n"
                + "金额：<b>¥" + amount + "</b>\n"
                + "买家：" + contact + "\n"
                + "备注：" + (remark != null ? remark : "无");

        String keyboard = "{\"inline_keyboard\":[[" +
                "{\"text\":\"✅ 确认收款\",\"callback_data\":\"confirm:" + orderNo + "\"}," +
                "{\"text\":\"❌ 关闭订单\",\"callback_data\":\"close:" + orderNo + "\"}" +
                "]]}";

        String body = mapper.writeValueAsString(Map.of(
                "chat_id", chatId,
                "text", text,
                "parse_mode", "HTML",
                "reply_markup", mapper.readTree(keyboard)
        ));
        Request req = new Request.Builder()
                .url("https://api.telegram.org/bot" + botToken + "/sendMessage")
                .post(RequestBody.create(body, JSON))
                .build();
        try (Response resp = http.newCall(req).execute()) {
            JsonNode node = mapper.readTree(resp.body().string());
            if (!node.path("ok").asBoolean()) {
                throw new RuntimeException("Telegram 发送失败：" + node.path("description").asText());
            }
            return String.valueOf(node.path("result").path("message_id").asLong());
        }
    }

    /**
     * 编辑已发送的消息（移除按钮，显示结果文案）
     *
     * @param botToken  Bot Token
     * @param chatId    chat_id
     * @param messageId 原消息 ID
     * @param newText   替换文本
     */
    public void editMessage(String botToken, String chatId,
                            String messageId, String newText) throws IOException {
        String body = mapper.writeValueAsString(Map.of(
                "chat_id", chatId,
                "message_id", Long.parseLong(messageId),
                "text", newText,
                "parse_mode", "HTML"
        ));
        Request req = new Request.Builder()
                .url("https://api.telegram.org/bot" + botToken + "/editMessageText")
                .post(RequestBody.create(body, JSON))
                .build();
        try (Response resp = http.newCall(req).execute()) {
            // 编辑失败不阻断主流程，仅记录日志
            JsonNode node = mapper.readTree(resp.body().string());
            if (!node.path("ok").asBoolean()) {
                log.warn("Telegram 编辑消息失败：{}", node.path("description").asText());
            }
        }
    }
}
