package com.portfolio.demo.notification.messaging;

import com.portfolio.demo.common.event.OrderPlacedEvent;
import com.portfolio.demo.notification.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

/**
 * Exercises the Kafka listener handler logic directly (no broker), verifying it
 * delegates the event to the notification service.
 */
@ExtendWith(MockitoExtension.class)
class OrderEventListenerTest {

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private OrderEventListener listener;

    @Test
    void delegatesEventToService() {
        OrderPlacedEvent event = new OrderPlacedEvent(
                1L, "ORD-XYZ", "Ada Lovelace", "ada@example.com",
                new BigDecimal("100.00"), List.of(), Instant.now());

        listener.onOrderPlaced(event, "corr-123");

        ArgumentCaptor<OrderPlacedEvent> captor = ArgumentCaptor.forClass(OrderPlacedEvent.class);
        verify(notificationService).handleOrderPlaced(captor.capture());
        assertThat(captor.getValue().orderNumber()).isEqualTo("ORD-XYZ");
    }
}
