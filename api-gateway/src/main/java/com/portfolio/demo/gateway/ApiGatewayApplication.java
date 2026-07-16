package com.portfolio.demo.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Cloud Gateway: the single entry point for clients. Routes requests to
 * downstream services resolved from Eureka via {@code lb://} URIs, and applies
 * global filters for request logging and correlation-id propagation.
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
