package com.portfolio.demo.common.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Domain event published by order-service to Kafka when an order is created and
 * consumed by notification-service. Demonstrates event-driven decoupling: the
 * order flow does not call the notification service directly.
 */
public record OrderPlacedEvent(
        Long orderId,
        String orderNumber,
        String customerName,
        String customerEmail,
        BigDecimal totalAmount,
        List<OrderLineItemDTO> items,
        Instant placedAt
) {
}
