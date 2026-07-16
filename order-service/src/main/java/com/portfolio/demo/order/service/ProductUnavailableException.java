package com.portfolio.demo.order.service;

public class ProductUnavailableException extends RuntimeException {
    public ProductUnavailableException(Long productId) {
        super("Product " + productId + " could not be validated (product-service unavailable or product missing)");
    }
}
