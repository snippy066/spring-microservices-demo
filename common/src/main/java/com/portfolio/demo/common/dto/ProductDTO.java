package com.portfolio.demo.common.dto;

import java.math.BigDecimal;

/**
 * Shared representation of a product exchanged between services.
 * Returned by product-service and consumed by order-service over OpenFeign.
 */
public record ProductDTO(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stockQuantity
) {
}
