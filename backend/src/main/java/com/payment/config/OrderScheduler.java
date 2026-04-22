package com.payment.config;

import com.payment.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 订单定时调度任务
 *
 * @author dev
 * @date 2026-04-22
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderScheduler {

    private final OrderService orderService;

    /**
     * 每分钟扫描一次，关闭超时未付款订单并释放尾差
     */
    @Scheduled(fixedDelay = 60_000)
    public void closeExpiredOrders() {
        orderService.closeExpiredOrders();
    }
}
