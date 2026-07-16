package com.portfolio.demo.order.client;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ProductClientFallbackTest {

    @Test
    void returnsNullToSignalUnavailability() {
        ProductClientFallback fallback = new ProductClientFallback();
        assertThat(fallback.getProduct(1L)).isNull();
    }
}
