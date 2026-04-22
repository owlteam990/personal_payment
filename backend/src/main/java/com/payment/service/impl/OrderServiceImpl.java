package com.payment.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.dto.req.CreateOrderReq;
import com.payment.dto.resp.CreateOrderResp;
import com.payment.dto.resp.OrderDetailResp;
import com.payment.dto.resp.OrderStatusResp;
import com.payment.entity.CardKey;
import com.payment.entity.Order;
import com.payment.entity.PaymentCode;
import com.payment.entity.Product;
import com.payment.enums.DeliveryType;
import com.payment.enums.OrderStatus;
import com.payment.enums.PayType;
import com.payment.notify.FeishuClient;
import com.payment.notify.FeishuNotifyHandler;
import com.payment.notify.TelegramClient;
import com.payment.notify.TelegramNotifyHandler;
import com.payment.repository.CardKeyRepository;
import com.payment.repository.NotifyConfigRepository;
import com.payment.repository.OrderRepository;
import com.payment.repository.PaymentCodeRepository;
import com.payment.repository.ProductRepository;
import com.payment.service.OrderService;
import com.payment.util.AmountTailUtil;
import com.payment.util.OrderNoUtil;
import com.payment.util.QrCodeUtil;
import okhttp3.OkHttpClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * 订单服务实现
 *
 * @author dev
 * @date 2026-04-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CardKeyRepository cardKeyRepository;
    private final PaymentCodeRepository paymentCodeRepository;
    private final NotifyConfigRepository notifyConfigRepository;
    private final AmountTailUtil amountTailUtil;
    private final SimpMessagingTemplate messagingTemplate;
    private final OkHttpClient okHttpClient;
    private final ObjectMapper objectMapper;

    // 飞书/Telegram 为可选 Bean，用 Optional 注入防止未启用时报错
    private final Optional<FeishuNotifyHandler> feishuHandler;
    private final Optional<TelegramNotifyHandler> telegramHandler;

    // 开放 API 回调服务（使用 Optional 避免循环依赖，懒注入）
    @org.springframework.context.annotation.Lazy
    private final com.payment.service.OpenApiService openApiService;

    @Value("${order.expire-minutes:15}")
    private int expireMinutes;

    /**
     * 买家创建订单：生成专属金额、展示收款码
     *
     * @param merchantId 商户 ID（来自 URL 路径）
     * @param req        下单请求
     * @return 订单信息（含专属金额和收款码）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CreateOrderResp createOrder(Long merchantId, CreateOrderReq req) {
        // 1. 校验商品属于该商户且已上架
        Product product = productRepository.findById(req.getProductId())
                .filter(p -> p.getStatus() == 1 && merchantId.equals(p.getMerchantId()))
                .orElseThrow(() -> new IllegalArgumentException("商品不存在或已下架"));

        // 2. 按权重随机选取该商户启用的收款码
        List<PaymentCode> enabledCodes = paymentCodeRepository
                .findByMerchantIdAndPayTypeAndEnabled(merchantId, req.getPayType(), 1);
        PaymentCode paymentCode = selectByWeight(enabledCodes);

        // 3. 生成专属支付金额（原价 + 唯一尾差）
        var payAmount = amountTailUtil.acquire(product.getId(), product.getPrice());

        // 4. 创建订单记录
        Order order = new Order();
        order.setMerchantId(merchantId);
        order.setOrderNo(OrderNoUtil.generate());
        order.setProductId(product.getId());
        order.setBuyerContact(req.getBuyerContact());
        order.setBuyerRemark(req.getBuyerRemark());
        order.setOriginAmount(product.getPrice());
        order.setPayAmount(payAmount);
        order.setStatus(OrderStatus.PENDING_PAY.getCode());
        order.setPayType(req.getPayType());
        order.setExpiredAt(LocalDateTime.now().plusMinutes(expireMinutes));
        orderRepository.save(order);

        // 5. 构建收款码（支付宝动态生成含金额二维码，微信返回静态图片 URL）
        CreateOrderResp resp = new CreateOrderResp();
        resp.setOrderNo(order.getOrderNo());
        resp.setPayAmount(payAmount);
        resp.setPayType(req.getPayType());
        resp.setExpiredAt(order.getExpiredAt());

        if (req.getPayType() == PayType.ALIPAY.getCode()) {
            // 支付宝：拼接金额参数，重新生成二维码
            String urlWithAmount = paymentCode.getQrContent()
                    + "?amount=" + payAmount.toPlainString();
            resp.setQrImageUrl(QrCodeUtil.encode(urlWithAmount));
            resp.setDynamicQr(true);
        } else {
            // 微信：从 qrContent 重新生成干净二维码（去除原图背景装饰）
            resp.setQrImageUrl(QrCodeUtil.encode(paymentCode.getQrContent()));
            resp.setDynamicQr(false);
        }

        return resp;
    }

    /**
     * 查询订单当前状态（买家等待页轮询使用）
     *
     * @param orderNo 订单号
     * @return 订单状态
     */
    @Override
    @Transactional(readOnly = true)
    public OrderStatusResp getOrderStatus(String orderNo) {
        Order order = findOrderOrThrow(orderNo);
        OrderStatus status = OrderStatus.fromCode(order.getStatus());

        OrderStatusResp resp = new OrderStatusResp();
        resp.setOrderNo(orderNo);
        resp.setStatus(order.getStatus());
        resp.setStatusDesc(status != null ? status.getDesc() : "未知");

        // 已完成时返回发货内容
        if (order.getStatus() == OrderStatus.COMPLETED.getCode()) {
            resp.setDeliveryContent(order.getDeliveryContent());
        }

        return resp;
    }

    /**
     * 查询当前商户的待确认订单（商家管理端首页）
     *
     * @param merchantId 商户 ID
     * @return 待确认订单列表，按下单时间正序
     */
    @Override
    @Transactional(readOnly = true)
    public List<OrderDetailResp> listPendingOrders(Long merchantId) {
        List<Order> orders = (merchantId != null)
                ? orderRepository.findByMerchantIdAndStatusOrderByCreatedAtAsc(merchantId, OrderStatus.PENDING_CONFIRM.getCode())
                : orderRepository.findByStatusOrderByCreatedAtAsc(OrderStatus.PENDING_CONFIRM.getCode());
        return orders.stream().map(this::toDetailResp).collect(Collectors.toList());
    }

    /**
     * 商家确认收款，触发自动发货
     *
     * @param orderNo 订单号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOrder(String orderNo) {
        Order order = findOrderOrThrow(orderNo);

        // 1. 校验状态：只有待确认状态才能确认
        if (order.getStatus() != OrderStatus.PENDING_CONFIRM.getCode()
                && order.getStatus() != OrderStatus.PENDING_PAY.getCode()) {
            throw new IllegalStateException("订单状态不允许确认操作");
        }

        // 2. 执行发货
        String deliveryContent = deliver(order);

        // 3. 更新订单状态
        order.setStatus(OrderStatus.COMPLETED.getCode());
        order.setDeliveryContent(deliveryContent);
        order.setConfirmedAt(LocalDateTime.now());
        order.setDeliveredAt(LocalDateTime.now());
        orderRepository.save(order);

        // 4. 释放尾差（开放 API 订单使用 merchantId 负值作为 bucket，普通订单使用 productId）
        releaseTail(order);

        // 5. WebSocket 推送买家页面状态更新
        pushStatusToClient(order);

        // 6. 更新聊天通知消息状态
        updateNotifyMessage(order.getNotifyMessageId(), true);

        // 7. 开放 API 异步回调商户
        openApiService.sendNotifyAsync(order);

        log.info("订单 {} 已确认收款，发货完成", orderNo);
    }

    /**
     * 商家关闭订单
     *
     * @param orderNo 订单号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeOrder(String orderNo) {
        Order order = findOrderOrThrow(orderNo);

        if (order.getStatus() == OrderStatus.COMPLETED.getCode()) {
            throw new IllegalStateException("已完成的订单不能关闭");
        }

        // 1. 更新状态
        order.setStatus(OrderStatus.CLOSED.getCode());
        orderRepository.save(order);

        // 2. 释放尾差
        releaseTail(order);

        // 3. 推送买家页面状态更新
        pushStatusToClient(order);

        // 4. 更新聊天通知消息
        updateNotifyMessage(order.getNotifyMessageId(), false);

        // 5. 开放 API 异步回调商户
        openApiService.sendNotifyAsync(order);

        log.info("订单 {} 已关闭", orderNo);
    }

    /**
     * 分页查询历史订单
     *
     * @param status   订单状态（null 表示查全部）
     * @param pageable 分页参数
     * @return 分页订单数据
     */
    @Override
    @Transactional(readOnly = true)
    public Page<OrderDetailResp> listOrders(Long merchantId, Integer status, Pageable pageable) {
        Page<Order> page;
        if (merchantId != null && status != null) {
            page = orderRepository.findByMerchantIdAndStatus(merchantId, status, pageable);
        } else if (merchantId != null) {
            page = orderRepository.findByMerchantId(merchantId, pageable);
        } else if (status != null) {
            page = orderRepository.findByStatus(status, pageable);
        } else {
            page = orderRepository.findAll(pageable);
        }
        return page.map(this::toDetailResp);
    }

    /**
     * 定时扫描并关闭超时未付款订单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeExpiredOrders() {
        List<Order> expired = orderRepository.findByStatusAndExpiredAtBefore(
                OrderStatus.PENDING_PAY.getCode(), LocalDateTime.now());

        for (Order order : expired) {
            order.setStatus(OrderStatus.CLOSED.getCode());
            orderRepository.save(order);
            releaseTail(order);
        }

        if (!expired.isEmpty()) {
            log.info("定时关闭超时订单 {} 笔", expired.size());
        }
    }

    /**
     * 获取支付页数据（直接访问 payUrl 时补全二维码和金额）
     *
     * @param orderNo 订单号
     * @return 支付页所需数据（含重新生成的二维码）
     */
    @Override
    @Transactional(readOnly = true)
    public CreateOrderResp getPayInfo(String orderNo) {
        Order order = findOrderOrThrow(orderNo);

        // 1. 查找该商户对应支付方式的启用收款码
        List<PaymentCode> codes = paymentCodeRepository
                .findByMerchantIdAndPayTypeAndEnabled(order.getMerchantId(), order.getPayType(), 1);
        if (codes.isEmpty()) {
            throw new IllegalStateException("商户暂无可用收款码");
        }
        PaymentCode paymentCode = codes.get(0);

        // 2. 按原来的逻辑重新生成二维码
        CreateOrderResp resp = new CreateOrderResp();
        resp.setOrderNo(order.getOrderNo());
        resp.setPayAmount(order.getPayAmount());
        resp.setPayType(order.getPayType());
        resp.setExpiredAt(order.getExpiredAt());

        if (order.getPayType() == PayType.ALIPAY.getCode()) {
            // 支付宝：含金额的动态二维码
            String urlWithAmount = paymentCode.getQrContent()
                    + "?amount=" + order.getPayAmount().toPlainString();
            resp.setQrImageUrl(QrCodeUtil.encode(urlWithAmount));
            resp.setDynamicQr(true);
        } else {
            // 微信：从 qrContent 重新生成干净静态二维码
            resp.setQrImageUrl(QrCodeUtil.encode(paymentCode.getQrContent()));
            resp.setDynamicQr(false);
        }

        return resp;
    }

    /**
     * 买家点击"我已完成付款"：将订单状态推进到待商家确认，并通过飞书/Telegram 通知商家
     *
     * @param orderNo 订单号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitPayment(String orderNo) {
        Order order = findOrderOrThrow(orderNo);

        // 1. 仅待付款状态可提交
        if (order.getStatus() != OrderStatus.PENDING_PAY.getCode()) {
            return;
        }

        // 2. 状态推进到待确认
        order.setStatus(OrderStatus.PENDING_CONFIRM.getCode());
        orderRepository.save(order);

        // 3. 发通知（在事务提交后异步执行，但此处同步发送保证及时性）
        sendMerchantNotify(order);

        log.info("订单 {} 买家已确认付款，等待商家确认", orderNo);
    }

    // ----------------------------- 私有方法 -----------------------------

    /** 根据发货类型执行发货，返回发货内容（open-API 订单无商品，跳过发货） */
    private String deliver(Order order) {
        if (order.getProductId() == null) {
            return "";
        }
        Product product = productRepository.findById(order.getProductId()).orElseThrow();
        DeliveryType type = DeliveryType.fromCode(product.getDeliveryType());
        if (type == null) {
            return "";
        }

        return switch (type) {
            case CARD_KEY -> deliverCardKey(product.getId(), order.getId());
            case FIXED_CONTENT -> extractFixedContent(product.getDeliveryConfig());
            case WEBHOOK -> triggerWebhook(product.getDeliveryConfig(), order);
            case MANUAL -> "请等待商家手动发货";
        };
    }

    /** 卡密发货：取出一条未使用卡密 */
    private String deliverCardKey(Long productId, Long orderId) {
        CardKey cardKey = cardKeyRepository
                .findFirstByProductIdAndStatusOrderByIdAsc(productId, 0)
                .orElseThrow(() -> new IllegalStateException("卡密库存不足，请联系商家"));

        cardKey.setStatus(1);
        cardKey.setOrderId(orderId);
        cardKey.setUsedAt(LocalDateTime.now());
        cardKeyRepository.save(cardKey);

        return cardKey.getCardKey();
    }

    /** 固定内容发货：从商品配置中提取 content 字段 */
    private String extractFixedContent(String deliveryConfig) {
        // 简单字符串提取，生产环境替换为 Jackson 解析
        if (deliveryConfig != null && deliveryConfig.contains("\"content\"")) {
            int start = deliveryConfig.indexOf("\"content\"") + 11;
            int end = deliveryConfig.lastIndexOf("\"");
            if (start > 0 && end > start) {
                return deliveryConfig.substring(start, end);
            }
        }
        return deliveryConfig;
    }

    /** Webhook 发货：向商家配置的 URL 发送 POST 请求 */
    private String triggerWebhook(String deliveryConfig, Order order) {
        // TODO: 使用 OkHttp 向 deliveryConfig 中的 url 发送订单信息
        log.info("触发 Webhook 发货，订单 {}", order.getOrderNo());
        return "发货处理中，请稍候";
    }

    /** WebSocket 推送订单状态变更给买家等待页 */
    private void pushStatusToClient(Order order) {
        messagingTemplate.convertAndSend(
                "/topic/order/" + order.getOrderNo(),
                Map.of("status", order.getStatus(), "orderNo", order.getOrderNo())
        );
    }

    /** 更新聊天通知消息状态（飞书/Telegram 均尝试调用） */
    private void updateNotifyMessage(String messageId, boolean confirmed) {
        if (messageId == null) {
            return;
        }
        feishuHandler.ifPresent(h -> h.updateMessageStatus(messageId, confirmed));
        telegramHandler.ifPresent(h -> h.updateMessageStatus(messageId, confirmed));
    }

    /** 读取商户通知配置，通过飞书或 Telegram 发送新订单通知 */
    private void sendMerchantNotify(Order order) {
        String contact = maskContact(order.getBuyerContact());
        String amount = order.getPayAmount().toPlainString();

        // 飞书通知
        notifyConfigRepository.findByMerchantIdAndChannel(order.getMerchantId(), "feishu")
                .filter(cfg -> cfg.getEnabled() == 1)
                .ifPresent(cfg -> {
                    try {
                        Map<String, Object> json = objectMapper.readValue(cfg.getConfigJson(),
                                new TypeReference<>() {});
                        FeishuClient client = new FeishuClient(okHttpClient, objectMapper);
                        String token = client.getTenantAccessToken(
                                (String) json.get("appId"), (String) json.get("appSecret"));
                        String msgId = client.sendOrderCard(token, (String) json.get("receiveId"),
                                order.getOrderNo(), amount, contact, order.getBuyerRemark());
                        // 保存消息 ID 供后续更新状态
                        order.setNotifyMessageId(msgId);
                        orderRepository.save(order);
                    } catch (Exception e) {
                        log.error("飞书通知发送失败 orderNo={}", order.getOrderNo(), e);
                    }
                });

        // Telegram 通知
        notifyConfigRepository.findByMerchantIdAndChannel(order.getMerchantId(), "telegram")
                .filter(cfg -> cfg.getEnabled() == 1)
                .ifPresent(cfg -> {
                    try {
                        Map<String, Object> json = objectMapper.readValue(cfg.getConfigJson(),
                                new TypeReference<>() {});
                        TelegramClient client = new TelegramClient(okHttpClient, objectMapper);
                        String msgId = client.sendOrderMessage(
                                (String) json.get("botToken"), (String) json.get("chatId"),
                                order.getOrderNo(), amount, contact, order.getBuyerRemark());
                        if (order.getNotifyMessageId() == null) {
                            order.setNotifyMessageId(msgId);
                            orderRepository.save(order);
                        }
                    } catch (Exception e) {
                        log.error("Telegram 通知发送失败 orderNo={}", order.getOrderNo(), e);
                    }
                });
    }

    /** 按权重随机选取收款码，总权重为 0 时抛出异常 */
    private PaymentCode selectByWeight(List<PaymentCode> codes) {
        if (codes.isEmpty()) {
            throw new IllegalArgumentException("该支付方式暂未开放");
        }
        int totalWeight = codes.stream().mapToInt(PaymentCode::getWeight).sum();
        if (totalWeight <= 0) {
            throw new IllegalArgumentException("该支付方式暂未开放");
        }
        int rand = ThreadLocalRandom.current().nextInt(totalWeight);
        int cumulative = 0;
        for (PaymentCode code : codes) {
            cumulative += code.getWeight();
            if (rand < cumulative) {
                return code;
            }
        }
        return codes.get(codes.size() - 1);
    }

    /**
     * 释放订单占用的尾差
     * 开放 API 订单（productId=null）使用 -merchantId 作为 bucket；普通订单使用 productId
     */
    private void releaseTail(Order order) {
        if (order.getProductId() != null) {
            Product product = productRepository.findById(order.getProductId()).orElse(null);
            if (product != null) {
                amountTailUtil.release(product.getId(), order.getPayAmount(), product.getPrice());
            }
        } else {
            amountTailUtil.release(-order.getMerchantId(), order.getPayAmount(), order.getOriginAmount());
        }
    }

    /** 查询订单，不存在时抛出异常 */
    private Order findOrderOrThrow(String orderNo) {
        return orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new IllegalArgumentException("订单不存在：" + orderNo));
    }

    /** Order 转 OrderDetailResp */
    private OrderDetailResp toDetailResp(Order order) {
        // open-API 订单 productId 为 null，直接跳过查询
        Product product = order.getProductId() != null
                ? productRepository.findById(order.getProductId()).orElse(null)
                : null;
        OrderStatus status = OrderStatus.fromCode(order.getStatus());
        PayType payType = PayType.fromCode(order.getPayType());

        OrderDetailResp resp = new OrderDetailResp();
        resp.setOrderNo(order.getOrderNo());
        // open-API 订单无商品，使用 subject 作为商品名
        String productName = product != null ? product.getName()
                : (order.getSubject() != null ? order.getSubject() : "API订单");
        resp.setProductName(productName);
        resp.setPayAmount(order.getPayAmount());
        resp.setPayTypeDesc(payType != null ? payType.getDesc() : "未知");
        resp.setBuyerContact(maskContact(order.getBuyerContact()));
        resp.setBuyerRemark(order.getBuyerRemark());
        resp.setStatus(order.getStatus());
        resp.setStatusDesc(status != null ? status.getDesc() : "未知");
        resp.setCreatedAt(order.getCreatedAt());
        resp.setExpiredAt(order.getExpiredAt());
        resp.setConfirmedAt(order.getConfirmedAt());
        return resp;
    }

    /** 脱敏处理联系方式：邮箱保留首字符和域名，手机号保留前3后4 */
    private String maskContact(String contact) {
        if (contact == null) {
            return "";
        }
        if (contact.contains("@")) {
            int at = contact.indexOf('@');
            return contact.charAt(0) + "***" + contact.substring(at);
        }
        if (contact.length() == 11) {
            return contact.substring(0, 3) + "****" + contact.substring(7);
        }
        return contact;
    }
}
