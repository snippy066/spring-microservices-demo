package com.portfolio.demo.order.service;

import com.portfolio.demo.common.dto.ProductDTO;
import com.portfolio.demo.common.event.OrderLineItemDTO;
import com.portfolio.demo.common.event.OrderPlacedEvent;
import com.portfolio.demo.order.client.ProductClient;
import com.portfolio.demo.order.domain.Order;
import com.portfolio.demo.order.domain.OrderItem;
import com.portfolio.demo.order.messaging.OrderEventPublisher;
import com.portfolio.demo.order.repository.OrderRepository;
import com.portfolio.demo.order.web.CreateOrderRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository repository;
    private final ProductClient productClient;
    private final OrderEventPublisher eventPublisher;

    public OrderService(OrderRepository repository, ProductClient productClient,
                        OrderEventPublisher eventPublisher) {
        this.repository = repository;
        this.productClient = productClient;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Order placeOrder(CreateOrderRequest request) {
        Order order = new Order(generateOrderNumber(), request.customerName(), request.customerEmail());
        BigDecimal total = BigDecimal.ZERO;

        for (CreateOrderRequest.OrderLineRequest line : request.items()) {
            // Synchronous, resilient call to product-service. If it is unavailable
            // the Feign fallback returns null and we fail the order cleanly.
            ProductDTO product = productClient.getProduct(line.productId());
            if (product == null) {
                throw new ProductUnavailableException(line.productId());
            }
            BigDecimal lineTotal = product.price().multiply(BigDecimal.valueOf(line.quantity()));
            total = total.add(lineTotal);
            order.addItem(new OrderItem(product.id(), product.name(), line.quantity(), product.price()));
        }

        order.setTotalAmount(total);
        Order saved = repository.save(order);
        log.info("Created order {} total={}", saved.getOrderNumber(), saved.getTotalAmount());

        eventPublisher.publish(toEvent(saved));
        return saved;
    }

    @Transactional(readOnly = true)
    public Order findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return repository.findAll();
    }

    private static OrderPlacedEvent toEvent(Order order) {
        List<OrderLineItemDTO> items = order.getItems().stream()
                .map(i -> new OrderLineItemDTO(i.getProductId(), i.getProductName(),
                        i.getQuantity(), i.getPrice()))
                .toList();
        return new OrderPlacedEvent(
                order.getId(), order.getOrderNumber(), order.getCustomerName(),
                order.getCustomerEmail(), order.getTotalAmount(), items, Instant.now());
    }

    private static String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
