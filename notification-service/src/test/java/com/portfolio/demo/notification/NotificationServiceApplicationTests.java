package com.portfolio.demo.notification;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Context-load test. The Kafka listener container is disabled and Eureka is off,
 * so the context starts without a broker or registry.
 */
@SpringBootTest
class NotificationServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
