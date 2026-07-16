package com.portfolio.demo.order;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Context-load test. Uses H2, Eureka disabled and a (never-contacted) Kafka
 * producer config, so it needs no running infrastructure.
 */
@SpringBootTest
class OrderServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
