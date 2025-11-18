package com.monorepo.circuitbreaker;

import com.monorepo.common.circuitclient.RedisPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class CircuitStatePublisher {

    @Bean
    public RedisPublisher redisPublisher(StringRedisTemplate redisTemplate) {
        return new RedisPublisher(redisTemplate);
    }
}
