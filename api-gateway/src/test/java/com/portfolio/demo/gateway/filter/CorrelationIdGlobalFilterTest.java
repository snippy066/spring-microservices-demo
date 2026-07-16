package com.portfolio.demo.gateway.filter;

import com.portfolio.demo.common.web.CorrelationConstants;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class CorrelationIdGlobalFilterTest {

    private final CorrelationIdGlobalFilter filter = new CorrelationIdGlobalFilter();

    @Test
    void generatesCorrelationIdWhenMissing() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/products/1"));

        AtomicReference<String> forwarded = new AtomicReference<>();
        GatewayFilterChain chain = ex -> {
            forwarded.set(ex.getRequest().getHeaders().getFirst(CorrelationConstants.CORRELATION_ID_HEADER));
            return Mono.empty();
        };

        StepVerifier.create(filter.filter(exchange, chain)).verifyComplete();

        assertThat(forwarded.get()).isNotBlank();
        assertThat(exchange.getResponse().getHeaders()
                .getFirst(CorrelationConstants.CORRELATION_ID_HEADER))
                .isEqualTo(forwarded.get());
    }

    @Test
    void preservesExistingCorrelationId() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/products/1")
                        .header(CorrelationConstants.CORRELATION_ID_HEADER, "abc-123"));

        AtomicReference<ServerWebExchange> seen = new AtomicReference<>();
        GatewayFilterChain chain = ex -> {
            seen.set(ex);
            return Mono.empty();
        };

        StepVerifier.create(filter.filter(exchange, chain)).verifyComplete();

        assertThat(seen.get().getRequest().getHeaders()
                .getFirst(CorrelationConstants.CORRELATION_ID_HEADER)).isEqualTo("abc-123");
    }
}
