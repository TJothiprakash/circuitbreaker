package com.monorepo.common.circuitclient;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class CircuitBreakerManager {
    private final Map<String, CircuitState> circuitStates = new ConcurrentHashMap<>();

    public void setState(String service, CircuitState state) {
        circuitStates.put(service, state);
    }

    public CircuitState getState(String service) {
        return circuitStates.getOrDefault(service, CircuitState.CLOSED);
    }

    public boolean allowRequest(String service) {
        CircuitState state = getState(service);
        return state != CircuitState.OPEN;
    }
}
