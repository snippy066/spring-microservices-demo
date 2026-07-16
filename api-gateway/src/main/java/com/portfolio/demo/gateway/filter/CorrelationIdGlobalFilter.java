package com.portfolio.demo.gateway.filter;

import com.portfolio.demo.common.web.CorrelationConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Global gateway filter that ensures every request carries a correlation id and
 * logs the request/response. If the incoming request has no correlation id one
 * is generated; the id is forwarded to downstream services and returned to the
 * client so a request can be followed end-to-end (complementing Brave trace ids).
 */
@Component
public class CorrelationIdGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(CorrelationIdGlobalFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String correlationId = request.getHeaders().getFirst(CorrelationConstants.CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }
        final String id = correlationId;

        ServerHttpRequest mutated = request.mutate()
                .header(CorrelationConstants.CORRELATION_ID_HEADER, id)
                .build();

        exchange.getResponse().getHeaders()
                .set(CorrelationConstants.CORRELATION_ID_HEADER, id);

        log.info("Gateway -> [{}] {} {} (correlationId={})",
                request.getMethod(), request.getURI().getPath(),
                request.getRemoteAddress(), id);

        long start = System.currentTimeMillis();
        return chain.filter(exchange.mutate().request(mutated).build())
                .doOnSuccess(v -> log.info("Gateway <- {} {} completed status={} in {}ms (correlationId={})",
                        request.getMethod(), request.getURI().getPath(),
                        exchange.getResponse().getStatusCode(),
                        System.currentTimeMillis() - start, id));
    }

    @Override
    public int getOrder() {
        // Run early so the correlation id is present for all subsequent filters.
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
