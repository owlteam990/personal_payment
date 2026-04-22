package com.payment;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.test.context.TestConfiguration;
import redis.embedded.RedisServer;

/**
 * 测试环境嵌入式 Redis 配置
 *
 * @author dev
 * @date 2026-04-22
 */
@TestConfiguration
public class EmbeddedRedisConfig {

    private RedisServer redisServer;

    @PostConstruct
    public void start() throws Exception {
        redisServer = new RedisServer(6379);
        redisServer.start();
    }

    @PreDestroy
    public void stop() throws Exception {
        if (redisServer != null) {
            redisServer.stop();
        }
    }
}
