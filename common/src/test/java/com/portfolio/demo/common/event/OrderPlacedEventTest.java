package com.portfolio.demo.common.event;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class OrderPlacedEventTest {

    @Test
    void holdsProvidedValues() {
        var item = new OrderLineItemDTO(1L, "Keyboard", 2, new BigDecimal("49.99"));
        var now = Instant.now();
        var event = new OrderPlacedEvent(
                10L, "ORD-1", "Ada Lovelace", "ada@example.com",
                new BigDecimal("99.98"), List.of(item), now);

        assertEquals(10L, event.orderId());
        assertEquals("ORD-1", event.orderNumber());
        assertEquals(1, event.items().size());
        assertEquals("Keyboard", event.items().get(0).productName());
        assertSame(now, event.placedAt());
    }
}
