package com.portfolio.demo.notification.service;

import com.portfolio.demo.common.event.OrderPlacedEvent;
import com.portfolio.demo.notification.domain.Notification;
import com.portfolio.demo.notification.repository.NotificationRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository repository;

    @InjectMocks
    private NotificationService service;

    @Test
    void handleOrderPlacedBuildsAndStoresNotification() {
        when(repository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderPlacedEvent event = new OrderPlacedEvent(
                1L, "ORD-XYZ", "Ada Lovelace", "ada@example.com",
                new BigDecimal("100.00"), List.of(), Instant.now());

        Notification result = service.handleOrderPlaced(event);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        org.mockito.Mockito.verify(repository).save(captor.capture());

        assertThat(result.getOrderNumber()).isEqualTo("ORD-XYZ");
        assertThat(captor.getValue().getMessage()).contains("ORD-XYZ", "Ada Lovelace");
        assertThat(captor.getValue().getTotalAmount()).isEqualByComparingTo("100.00");
    }
}
