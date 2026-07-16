package com.portfolio.demo.product;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Product catalog service: REST CRUD over a relational store, registered with
 * Eureka and queried by order-service (via OpenFeign) to validate and price
 * products.
 */
@SpringBootApplication
public class ProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }
}
