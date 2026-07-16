package com.portfolio.demo.order.web;

import com.portfolio.demo.order.domain.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderNumber,
        String customerName,
        String customerEmail,
        BigDecimal totalAmount,
        String status,
        Instant createdAt,
        List<Line> items
) {
    public record Line(Long productId, String productName, Integer quantity, BigDecimal price) {
    }

    public static OrderResponse from(Order order) {
        List<Line> lines = order.getItems().stream()
                .map(i -> new Line(i.getProductId(), i.getProductName(), i.getQuantity(), i.getPrice()))
                .toList();
        return new OrderResponse(
                order.getId(), order.getOrderNumber(), order.getCustomerName(),
                order.getCustomerEmail(), order.getTotalAmount(), order.getStatus(),
                order.getCreatedAt(), lines);
    }
}
