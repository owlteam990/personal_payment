package com.payment.notify;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.IOException;

/**
 * 飞书 HTTP 客户端工具（无状态，按需传入配置）
 *
 * @author dev
 * @date 2026-04-22
 */
@Slf4j
public class FeishuClient {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final String BASE_URL = "https://open.feishu.cn/open-apis";

    private final OkHttpClient http;
    private final ObjectMapper mapper;

    public FeishuClient(OkHttpClient http, ObjectMapper mapper) {
        this.http = http;
        this.mapper = mapper;
    }

    /**
     * 获取 tenant_access_token
     *
     * @param appId     飞书应用 App ID
     * @param appSecret 飞书应用 App Secret
     * @return tenant_access_token，失败时抛出异常
     */
    public String getTenantAccessToken(String appId, String appSecret) throws IOException {
        String body = mapper.writeValueAsString(
                java.util.Map.of("app_id", appId, "app_secret", appSecret));
        Request req = new Request.Builder()
                .url(BASE_URL + "/auth/v3/tenant_access_token/internal")
                .post(RequestBody.create(body, JSON))
                .build();
        try (Response resp = http.newCall(req).execute()) {
            JsonNode node = mapper.readTree(resp.body().string());
            if (node.path("code").asInt() != 0) {
                throw new RuntimeException("飞书获取Token失败：" + node.path("msg").asText());
            }
            return node.path("tenant_access_token").asText();
        }
    }

    /**
     * 向指定用户发送文本消息
     *
     * @param token     tenant_access_token
     * @param openId    接收人 open_id
     * @param text      消息内容
     * @return 飞书消息 ID
     */
    public String sendTextMessage(String token, String openId, String text) throws IOException {
        String content = mapper.writeValueAsString(java.util.Map.of("text", text));
        String body = mapper.writeValueAsString(java.util.Map.of(
                "receive_id", openId,
                "msg_type", "text",
                "content", content
        ));
        Request req = new Request.Builder()
                .url(BASE_URL + "/im/v1/messages?receive_id_type=open_id")
                .addHeader("Authorization", "Bearer " + token)
                .post(RequestBody.create(body, JSON))
                .build();
        try (Response resp = http.newCall(req).execute()) {
            JsonNode node = mapper.readTree(resp.body().string());
            if (node.path("code").asInt() != 0) {
                throw new RuntimeException("飞书发送消息失败：" + node.path("msg").asText());
            }
            return node.path("data").path("message_id").asText();
        }
    }

    /**
     * 向指定用户发送交互卡片消息（新订单通知）
     *
     * @param token   tenant_access_token
     * @param openId  接收人 open_id
     * @param orderNo 订单号
     * @param amount  支付金额
     * @param contact 买家联系方式（已脱敏）
     * @param remark  买家备注
     * @return 消息 ID
     */
    public String sendOrderCard(String token, String openId,
                                String orderNo, String amount,
                                String contact, String remark) throws IOException {
        // 飞书交互卡片：显示订单信息 + 确认/关闭 按钮
        String card = "{"
                + "\"config\":{\"wide_screen_mode\":true},"
                + "\"header\":{\"title\":{\"tag\":\"plain_text\",\"content\":\"💰 新收款通知\"},\"template\":\"blue\"},"
                + "\"elements\":["
                + "{\"tag\":\"div\",\"fields\":["
                + "{\"is_short\":true,\"text\":{\"tag\":\"lark_md\",\"content\":\"**订单号**\\n" + orderNo + "\"}},"
                + "{\"is_short\":true,\"text\":{\"tag\":\"lark_md\",\"content\":\"**金额**\\n¥" + amount + "\"}}"
                + "]},"
                + "{\"tag\":\"div\",\"fields\":["
                + "{\"is_short\":true,\"text\":{\"tag\":\"lark_md\",\"content\":\"**买家**\\n" + contact + "\"}},"
                + "{\"is_short\":true,\"text\":{\"tag\":\"lark_md\",\"content\":\"**备注**\\n" + (remark != null ? remark : "无") + "\"}}"
                + "]},"
                + "{\"tag\":\"action\",\"actions\":["
                + "{\"tag\":\"button\",\"text\":{\"tag\":\"plain_text\",\"content\":\"✅ 确认收款\"},\"type\":\"primary\","
                + "\"value\":{\"type\":\"confirm\",\"orderNo\":\"" + orderNo + "\"}},"
                + "{\"tag\":\"button\",\"text\":{\"tag\":\"plain_text\",\"content\":\"❌ 关闭订单\"},\"type\":\"danger\","
                + "\"value\":{\"type\":\"close\",\"orderNo\":\"" + orderNo + "\"}}"
                + "]}"
                + "]}";

        String body = mapper.writeValueAsString(java.util.Map.of(
                "receive_id", openId,
                "msg_type", "interactive",
                "content", card
        ));
        Request req = new Request.Builder()
                .url(BASE_URL + "/im/v1/messages?receive_id_type=open_id")
                .addHeader("Authorization", "Bearer " + token)
                .post(RequestBody.create(body, JSON))
                .build();
        try (Response resp = http.newCall(req).execute()) {
            JsonNode node = mapper.readTree(resp.body().string());
            if (node.path("code").asInt() != 0) {
                throw new RuntimeException("飞书发送卡片失败：" + node.path("msg").asText());
            }
            return node.path("data").path("message_id").asText();
        }
    }
}
