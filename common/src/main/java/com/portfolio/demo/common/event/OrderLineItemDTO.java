package com.portfolio.demo.common.event;

import java.math.BigDecimal;

/**
 * A single line item within an {@link OrderPlacedEvent}.
 */
public record OrderLineItemDTO(
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal price
) {
}
