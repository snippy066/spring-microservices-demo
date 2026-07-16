package com.portfolio.demo.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Notification service: a Kafka consumer that reacts to {@code OrderPlacedEvent}s
 * published by order-service and records a notification. It has no synchronous
 * dependency on the order flow, demonstrating event-driven decoupling.
 */
@SpringBootApplication
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
