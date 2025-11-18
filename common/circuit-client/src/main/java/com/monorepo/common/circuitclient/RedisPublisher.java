package com.monorepo.common.circuitclient;

import org.springframework.data.redis.core.StringRedisTemplate;

public class RedisPublisher {
    private final StringRedisTemplate redisTemplate;

    public RedisPublisher(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void publish(String channel, String message) {
        redisTemplate.convertAndSend(channel, message);
    }
}
