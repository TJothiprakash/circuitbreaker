package com.monorepo.common.circuitclient;

import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;

public class RedisSubscriber implements MessageListener {

    private final CircuitBreakerManager manager;

    public RedisSubscriber(CircuitBreakerManager manager) {
        this.manager = manager;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String payload = message.toString();
        String[] parts = payload.split(":");
        if (parts.length == 2) {
            String service = parts[0];
            CircuitState state = CircuitState.valueOf(parts[1]);
            manager.setState(service, state);
            System.out.println("Updated circuit state for " + service + " to " + state);
        }
    }
}
