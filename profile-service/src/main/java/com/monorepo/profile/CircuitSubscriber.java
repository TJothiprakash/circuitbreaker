package com.monorepo.profile;

import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CircuitSubscriber implements MessageListener {

    private final Map<String, String> circuitStates = new ConcurrentHashMap<>();

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String payload = new String(message.getBody());
        String[] parts = payload.split(":");
        circuitStates.put(parts[0], parts[1]); // e.g., PROFILE_SERVICE -> OPEN
    }

    public boolean isServiceAvailable(String service) {
        return "CLOSED".equals(circuitStates.getOrDefault(service, "CLOSED"));
    }
}

