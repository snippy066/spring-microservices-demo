package com.portfolio.demo.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Order service: creates orders, validates/prices them by calling product-service
 * through an OpenFeign client guarded by a Resilience4j circuit breaker (with a
 * fallback), persists them, and publishes an {@code OrderPlacedEvent} to Kafka.
 */
@SpringBootApplication
@EnableFeignClients
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
