package com.payment.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.dto.req.OpenCreateOrderReq;
import com.payment.dto.resp.OpenOrderResp;
import com.payment.dto.resp.OpenQueryResp;
import com.payment.entity.Merchant;
import com.payment.entity.Order;
import com.payment.entity.PaymentCode;
import com.payment.enums.OrderStatus;
import com.payment.enums.PayType;
import com.payment.repository.MerchantRepository;
import com.payment.repository.OrderRepository;
import com.payment.repository.PaymentCodeRepository;
import com.payment.service.OpenApiService;
import com.payment.util.AmountTailUtil;
import com.payment.util.OrderNoUtil;
import com.payment.util.QrCodeUtil;
import com.payment.util.SignUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 开放 API 服务实现
 *
 * @author dev
 * @date 2026-04-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OpenApiServiceImpl implements OpenApiService {

    private final MerchantRepository merchantRepository;
    private final OrderRepository orderRepository;
    private final PaymentCodeRepository paymentCodeRepository;
    private final AmountTailUtil amountTailUtil;
    private final OkHttpClient okHttpClient;
    private final ObjectMapper objectMapper;

    @Value("${open-api.buyer-base-url:http://localhost:3000}")
    private String buyerBaseUrl;

    @Value("${order.expire-minutes:15}")
    private int expireMinutes;

    /**
     * 创建支付订单：校验签名 → 选收款码 → 生成尾差金额 → 保存订单
     *
     * @param req 创建订单请求
     * @return 订单信息（含二维码）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OpenOrderResp createOrder(OpenCreateOrderReq req) {
        // 1. 验证商户 & 签名
        Merchant merchant = merchantRepository.findByAppId(req.getAppId())
                .filter(m -> m.getEnabled() == 1)
                .orElseThrow(() -> new IllegalArgumentException("appId 无效或商户已禁用"));

        verifySign(req, merchant.getAppSecret());

        // 2. 验证时间戳（防重放，5 分钟窗口）
        long reqTs = Long.parseLong(req.getTimestamp());
        long diff = Math.abs(System.currentTimeMillis() - reqTs);
        if (diff > 5 * 60 * 1000L) {
            throw new IllegalArgumentException("timestamp 与服务器时差超过 5 分钟，请检查本地时间");
        }

        // 3. 检查 outTradeNo 不重复
        if (orderRepository.findByMerchantIdAndOutTradeNo(merchant.getId(), req.getOutTradeNo()).isPresent()) {
            throw new IllegalArgumentException("outTradeNo 已存在，请勿重复提交");
        }

        // 4. 按权重选取收款码
        List<PaymentCode> codes = paymentCodeRepository
                .findByMerchantIdAndPayTypeAndEnabled(merchant.getId(), req.getPayType(), 1);
        if (codes.isEmpty()) {
            throw new IllegalArgumentException("该支付方式暂未开放");
        }
        PaymentCode paymentCode = selectByWeight(codes);

        // 5. 生成专属尾差金额（使用 merchantId 负值作为 bucket key，避免与商品 ID 冲突）
        BigDecimal originAmount = new BigDecimal(req.getAmount());
        BigDecimal payAmount = amountTailUtil.acquire(-merchant.getId(), originAmount);

        // 6. 创建订单
        Order order = new Order();
        order.setMerchantId(merchant.getId());
        order.setOutTradeNo(req.getOutTradeNo());
        order.setOrderNo(OrderNoUtil.generate());
        order.setPayAmount(payAmount);
        order.setOriginAmount(originAmount);
        order.setPayType(req.getPayType());
        order.setSubject(req.getSubject());
        order.setNotifyUrl(req.getNotifyUrl());
        order.setBuyerContact(req.getBuyerContact() != null ? req.getBuyerContact() : "");
        order.setStatus(OrderStatus.PENDING_PAY.getCode());
        order.setExpiredAt(LocalDateTime.now().plusMinutes(expireMinutes));
        order.setSource(1);
        orderRepository.save(order);

        // 7. 生成二维码
        String qrCode;
        if (req.getPayType() == PayType.ALIPAY.getCode()) {
            String urlWithAmount = paymentCode.getQrContent() + "?amount=" + payAmount.toPlainString();
            qrCode = QrCodeUtil.encode(urlWithAmount);
        } else {
            qrCode = QrCodeUtil.encode(paymentCode.getQrContent());
        }

        // 8. 构建响应
        OpenOrderResp resp = new OpenOrderResp();
        resp.setTradeNo(order.getOrderNo());
        resp.setOutTradeNo(order.getOutTradeNo());
        resp.setPayAmount(payAmount.toPlainString());
        resp.setPayType(order.getPayType());
        resp.setQrCode(qrCode);
        resp.setPayUrl(buyerBaseUrl + "/order/pay/" + order.getOrderNo());
        resp.setExpireTime(order.getExpiredAt());
        return resp;
    }

    /**
     * 查询订单状态
     *
     * @param appId      商户 App ID
     * @param tradeNo    系统订单号（与 outTradeNo 二选一）
     * @param outTradeNo 商户侧订单号（与 tradeNo 二选一）
     * @return 订单状态详情
     */
    @Override
    @Transactional(readOnly = true)
    public OpenQueryResp queryOrder(String appId, String tradeNo, String outTradeNo) {
        // 1. 验证商户
        Merchant merchant = merchantRepository.findByAppId(appId)
                .filter(m -> m.getEnabled() == 1)
                .orElseThrow(() -> new IllegalArgumentException("appId 无效"));

        // 2. 查询订单
        Order order;
        if (tradeNo != null && !tradeNo.isEmpty()) {
            order = orderRepository.findByOrderNo(tradeNo)
                    .orElseThrow(() -> new IllegalArgumentException("订单不存在"));
        } else if (outTradeNo != null && !outTradeNo.isEmpty()) {
            order = orderRepository.findByMerchantIdAndOutTradeNo(merchant.getId(), outTradeNo)
                    .orElseThrow(() -> new IllegalArgumentException("订单不存在"));
        } else {
            throw new IllegalArgumentException("tradeNo 和 outTradeNo 不能同时为空");
        }

        // 3. 验证订单归属
        if (!merchant.getId().equals(order.getMerchantId())) {
            throw new IllegalArgumentException("无权查询此订单");
        }

        // 4. 构建响应
        OrderStatus status = OrderStatus.fromCode(order.getStatus());
        OpenQueryResp resp = new OpenQueryResp();
        resp.setTradeNo(order.getOrderNo());
        resp.setOutTradeNo(order.getOutTradeNo());
        resp.setStatus(order.getStatus());
        resp.setStatusDesc(status != null ? status.getDesc() : "未知");
        resp.setPayAmount(order.getPayAmount().toPlainString());
        resp.setPayType(order.getPayType());
        resp.setSubject(order.getSubject());
        resp.setCreatedAt(order.getCreatedAt());
        resp.setPaidAt(order.getConfirmedAt());
        return resp;
    }

    /**
     * 向商户 notifyUrl 发送异步回调（非阻塞，失败仅记录日志）
     *
     * @param order 已更新状态的订单
     */
    @Override
    public void sendNotifyAsync(Order order) {
        if (order.getNotifyUrl() == null || order.getNotifyUrl().isEmpty()) {
            return;
        }
        if (order.getSource() == null || order.getSource() != 1) {
            return;
        }

        // 查询商户 appId 和 appSecret
        merchantRepository.findById(order.getMerchantId()).ifPresent(merchant -> {
            if (merchant.getAppSecret() == null) {
                return;
            }

            // 构建回调参数
            String timestamp = String.valueOf(System.currentTimeMillis());
            String nonce = UUID.randomUUID().toString().replace("-", "");
            OrderStatus statusEnum = OrderStatus.fromCode(order.getStatus());

            Map<String, String> params = new HashMap<>();
            params.put("appId", merchant.getAppId());
            params.put("tradeNo", order.getOrderNo());
            params.put("outTradeNo", order.getOutTradeNo() != null ? order.getOutTradeNo() : "");
            params.put("status", String.valueOf(order.getStatus()));
            params.put("statusDesc", statusEnum != null ? statusEnum.getDesc() : "");
            params.put("payAmount", order.getPayAmount().toPlainString());
            params.put("timestamp", timestamp);
            params.put("nonce", nonce);

            String sign = SignUtil.sign(params, merchant.getAppSecret());
            params.put("sign", sign);

            // 异步 POST
            CompletableFuture.runAsync(() -> {
                try {
                    String body = objectMapper.writeValueAsString(params);
                    Request httpReq = new Request.Builder()
                            .url(order.getNotifyUrl())
                            .post(RequestBody.create(body, MediaType.parse("application/json")))
                            .build();
                    try (var resp = okHttpClient.newCall(httpReq).execute()) {
                        log.info("开放 API 回调 orderNo={} status={} httpCode={}",
                                order.getOrderNo(), order.getStatus(), resp.code());
                    }
                } catch (Exception e) {
                    log.error("开放 API 回调失败 orderNo={} notifyUrl={}",
                            order.getOrderNo(), order.getNotifyUrl(), e);
                }
            });
        });
    }

    /** 按权重随机选取收款码 */
    private PaymentCode selectByWeight(List<PaymentCode> codes) {
        int total = codes.stream().mapToInt(PaymentCode::getWeight).sum();
        if (total <= 0) {
            throw new IllegalArgumentException("该支付方式暂未开放");
        }
        int rand = ThreadLocalRandom.current().nextInt(total);
        int cumulative = 0;
        for (PaymentCode code : codes) {
            cumulative += code.getWeight();
            if (rand < cumulative) {
                return code;
            }
        }
        return codes.get(codes.size() - 1);
    }

    /** 校验请求签名，失败则抛出异常 */
    private void verifySign(OpenCreateOrderReq req, String appSecret) {
        Map<String, String> params = new HashMap<>();
        params.put("appId", req.getAppId());
        params.put("timestamp", req.getTimestamp());
        params.put("nonce", req.getNonce());
        params.put("outTradeNo", req.getOutTradeNo());
        params.put("amount", req.getAmount());
        params.put("payType", String.valueOf(req.getPayType()));
        params.put("subject", req.getSubject());
        params.put("notifyUrl", req.getNotifyUrl());
        if (req.getBuyerContact() != null && !req.getBuyerContact().isEmpty()) {
            params.put("buyerContact", req.getBuyerContact());
        }

        if (!SignUtil.verify(params, req.getSign(), appSecret)) {
            throw new IllegalArgumentException("签名验证失败，请检查签名算法");
        }
    }
}
