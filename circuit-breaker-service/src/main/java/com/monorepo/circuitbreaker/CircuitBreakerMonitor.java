package com.monorepo.circuitbreaker;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class CircuitBreakerMonitor {

    private final RedisTemplate<String, Object> redisTemplate;
    private final RestTemplate restTemplate = new RestTemplate();

    public CircuitBreakerMonitor(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Scheduled(fixedDelay = 5000) // every 5 seconds
    public void checkProfileService() {
        String serviceKey = "PROFILE_SERVICE";
        try {
            restTemplate.getForEntity("http://localhost:8081/health", String.class);
            redisTemplate.opsForValue().set(serviceKey, "CLOSED");
        } catch (Exception e) {
            redisTemplate.opsForValue().set(serviceKey, "OPEN");
        }
    }
}
