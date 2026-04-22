package com.payment.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单号生成工具
 *
 * @author dev
 * @date 2026-04-22
 */
public final class OrderNoUtil {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private OrderNoUtil() {}

    /**
     * 生成订单号：时间戳（14位）+ 随机数（6位）
     * 示例：20260422143201381924
     *
     * @return 20 位订单号
     */
    public static String generate() {
        String timestamp = LocalDateTime.now().format(FMT);
        int random = ThreadLocalRandom.current().nextInt(100000, 999999);
        return timestamp + random;
    }
}
