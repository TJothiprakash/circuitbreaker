package com.monorepo.circuitbreaker;

import com.monorepo.common.circuitclient.RedisPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class HealthChecker {

    private static final Logger LOGGER = LoggerFactory.getLogger(HealthChecker.class);
    private final RestTemplate restTemplate = new RestTemplate();
    private final RedisPublisher publisher;

    private final String[] services = {"profile-service", "post-service"};
    private final String redisChannel = "circuit-updates";

    public HealthChecker(RedisPublisher publisher) {
        this.publisher = publisher;
    }

    @Scheduled(fixedRate = 5000)
    public void checkServices() {
        for (String service : services) {

            String url = "http://localhost:" + getPort(service) + "/health";
            LOGGER.info("🔍 Checking health of {}", service);

            try {
                ResponseEntity<String> response = restTemplate.exchange(
                        url, HttpMethod.GET, null, String.class
                );

                if (response.getStatusCode().is2xxSuccessful()) {
                    LOGGER.info("✅ {} is UP (HTTP {})", service, response.getStatusCode());
                    publisher.publish(redisChannel, service + ":CLOSED");
                } else {
                    LOGGER.warn("⚠ {} returned non-200 status: {}", service, response.getStatusCode());
                    publisher.publish(redisChannel, service + ":OPEN");
                }

            } catch (RestClientException ex) {
                // Could be timeout, connection refused, DNS error, etc.
                LOGGER.error("❌ {} is DOWN — {}", service, ex.getMessage());
                publisher.publish(redisChannel, service + ":OPEN");
            }
        }
    }

    private int getPort(String service) {
        switch (service) {
            case "profile-service": return 8081;
            case "post-service": return 8082;
            default: return 8080;
        }
    }
}
