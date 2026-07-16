package com.portfolio.demo.order.service;

import com.portfolio.demo.common.dto.ProductDTO;
import com.portfolio.demo.common.event.OrderPlacedEvent;
import com.portfolio.demo.order.client.ProductClient;
import com.portfolio.demo.order.domain.Order;
import com.portfolio.demo.order.messaging.OrderEventPublisher;
import com.portfolio.demo.order.repository.OrderRepository;
import com.portfolio.demo.order.web.CreateOrderRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository repository;

    @Mock
    private ProductClient productClient;

    @Mock
    private OrderEventPublisher eventPublisher;

    @InjectMocks
    private OrderService service;

    private CreateOrderRequest request(long productId, int qty) {
        return new CreateOrderRequest("Ada Lovelace", "ada@example.com",
                List.of(new CreateOrderRequest.OrderLineRequest(productId, qty)));
    }

    @Test
    void placeOrderPricesFromProductServiceAndPublishesEvent() {
        when(productClient.getProduct(1L)).thenReturn(
                new ProductDTO(1L, "Keyboard", "Mechanical", new BigDecimal("50.00"), 100));
        when(repository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order order = service.placeOrder(request(1L, 2));

        assertThat(order.getTotalAmount()).isEqualByComparingTo("100.00");
        assertThat(order.getItems()).hasSize(1);
        assertThat(order.getItems().get(0).getProductName()).isEqualTo("Keyboard");

        ArgumentCaptor<OrderPlacedEvent> captor = ArgumentCaptor.forClass(OrderPlacedEvent.class);
        verify(eventPublisher).publish(captor.capture());
        assertThat(captor.getValue().totalAmount()).isEqualByComparingTo("100.00");
    }

    /**
     * When product-service is unavailable the Feign circuit-breaker fallback returns
     * null; the service must fail cleanly and must NOT publish an event.
     */
    @Test
    void placeOrderFailsWhenProductClientFallbackReturnsNull() {
        when(productClient.getProduct(42L)).thenReturn(null); // simulates fallback / open circuit

        assertThatThrownBy(() -> service.placeOrder(request(42L, 1)))
                .isInstanceOf(ProductUnavailableException.class);

        verify(repository, never()).save(any());
        verify(eventPublisher, never()).publish(any());
    }
}
