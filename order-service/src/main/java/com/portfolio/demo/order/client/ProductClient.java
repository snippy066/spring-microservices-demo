package com.portfolio.demo.order.client;

import com.portfolio.demo.common.dto.ProductDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * OpenFeign client for product-service. The service is resolved via Eureka
 * ({@code name = "product-service"} -> {@code lb://product-service}) and every
 * call is wrapped in a Resilience4j circuit breaker (enabled via
 * {@code spring.cloud.openfeign.circuitbreaker.enabled=true}). When the call
 * fails or the circuit is open, {@link ProductClientFallback} is invoked.
 */
@FeignClient(name = "product-service", path = "/api/products", fallback = ProductClientFallback.class)
public interface ProductClient {

    @GetMapping("/{id}")
    ProductDTO getProduct(@PathVariable("id") Long id);
}
