package com.portfolio.demo.order.client;

import com.portfolio.demo.common.dto.ProductDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Circuit-breaker fallback for {@link ProductClient}. Invoked when product-service
 * is unavailable, times out, or the circuit is open. Returns {@code null} to signal
 * "product could not be validated"; {@code OrderService} translates this into a
 * 503-style {@code ProductUnavailableException} rather than failing hard.
 */
@Component
public class ProductClientFallback implements ProductClient {

    private static final Logger log = LoggerFactory.getLogger(ProductClientFallback.class);

    @Override
    public ProductDTO getProduct(Long id) {
        log.warn("Fallback: product-service unavailable, cannot validate product {}", id);
        return null;
    }
}
