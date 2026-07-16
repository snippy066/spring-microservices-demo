package com.portfolio.demo.notification.messaging;

import com.portfolio.demo.common.event.OrderPlacedEvent;
import com.portfolio.demo.common.web.CorrelationConstants;
import com.portfolio.demo.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Consumes {@code OrderPlacedEvent}s from Kafka and delegates to
 * {@link NotificationService}. The correlation-id header set by order-service is
 * read so async processing can be tied back to the originating request.
 */
@Component
public class OrderEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);

    private final NotificationService notificationService;

    public OrderEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "order-placed", groupId = "${spring.kafka.consumer.group-id}")
    public void onOrderPlaced(
            @Payload OrderPlacedEvent event,
            @Header(name = CorrelationConstants.CORRELATION_ID_KAFKA_HEADER, required = false) String correlationId) {
        log.info("Received OrderPlacedEvent order={} (correlationId={})",
                event.orderNumber(), correlationId);
        notificationService.handleOrderPlaced(event);
    }
}
