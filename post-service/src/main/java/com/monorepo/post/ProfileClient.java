package com.monorepo.post;

import com.monorepo.common.circuitclient.CircuitBreakerManager;
import com.monorepo.common.circuitclient.CircuitState;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class ProfileClient {

    private final RestTemplate restTemplate = new RestTemplate();
    private final CircuitBreakerManager circuitBreakerManager;

    public ProfileClient(CircuitBreakerManager circuitBreakerManager) {
        this.circuitBreakerManager = circuitBreakerManager;
    }

    public Map<String, String> getProfile(String id) {
        if (!circuitBreakerManager.allowRequest("profile-service")) {
            return Map.of("id", id, "name", "Unknown (Circuit Open)");
        }
        try {
            return restTemplate.getForObject("http://localhost:8081/profile/" + id, Map.class);
        } catch (Exception e) {
            circuitBreakerManager.setState("profile-service", CircuitState.OPEN);
            return Map.of("id", id, "name", "Unknown (Error)");
        }
    }
}
