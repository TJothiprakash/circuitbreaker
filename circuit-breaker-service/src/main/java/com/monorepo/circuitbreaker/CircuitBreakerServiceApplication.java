package com.monorepo.circuitbreaker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CircuitBreakerServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CircuitBreakerServiceApplication.class, args);
    }
}
