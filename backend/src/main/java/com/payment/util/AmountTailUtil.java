package com.payment.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

/**
 * 订单金额尾差工具
 * 用 Redis Set 管理每个商品价格下已占用的尾差（0.01~0.99），确保同时进行的订单金额唯一
 *
 * @author dev
 * @date 2026-04-22
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AmountTailUtil {

    private final StringRedisTemplate redisTemplate;

    private static final String KEY_PREFIX = "pay_tail:";
    /** Redis key 过期时间兜底，防止异常未释放导致尾差永久占用 */
    private static final long EXPIRE_MINUTES = 30;

    /**
     * 为订单占用一个尾差，返回含尾差的实际支付金额
     *
     * @param productId   商品 ID
     * @param originPrice 商品原价
     * @return 实际支付金额（原价 + 尾差）
     * @throws IllegalStateException 当前同价订单并发超过 99 笔时抛出
     */
    public BigDecimal acquire(Long productId, BigDecimal originPrice) {
        String key = buildKey(productId, originPrice);

        for (int cent = 1; cent <= 99; cent++) {
            Long added = redisTemplate.opsForSet().add(key, String.valueOf(cent));
            if (added != null && added > 0) {
                // 每次写入时刷新过期时间
                redisTemplate.expire(key, EXPIRE_MINUTES, TimeUnit.MINUTES);
                BigDecimal tail = BigDecimal.valueOf(cent, 2);
                return originPrice.add(tail);
            }
        }

        throw new IllegalStateException("当前下单人数过多，请稍后再试");
    }

    /**
     * 释放订单占用的尾差（订单完成或关闭时调用）
     *
     * @param productId   商品 ID
     * @param payAmount   订单实际支付金额
     * @param originPrice 商品原价
     */
    public void release(Long productId, BigDecimal payAmount, BigDecimal originPrice) {
        String key = buildKey(productId, originPrice);
        int cent = payAmount.subtract(originPrice)
                .multiply(BigDecimal.valueOf(100))
                .intValue();
        redisTemplate.opsForSet().remove(key, String.valueOf(cent));
    }

    private String buildKey(Long productId, BigDecimal originPrice) {
        return KEY_PREFIX + productId + ":" + originPrice.toPlainString();
    }
}
