package com.portfolio.demo.order.messaging;

import com.portfolio.demo.common.event.OrderPlacedEvent;
import com.portfolio.demo.common.web.CorrelationConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

/**
 * Publishes {@link OrderPlacedEvent}s to Kafka. The correlation id (if present in
 * the MDC) is attached as a message header so it flows through to the consumer,
 * preserving end-to-end traceability across the async boundary.
 */
@Component
public class OrderEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(OrderEventPublisher.class);

    public static final String TOPIC = "order-placed";

    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

    public OrderEventPublisher(KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(OrderPlacedEvent event) {
        String correlationId = MDC.get(CorrelationConstants.CORRELATION_ID_MDC_KEY);
        Message<OrderPlacedEvent> message = MessageBuilder
                .withPayload(event)
                .setHeader(org.springframework.kafka.support.KafkaHeaders.TOPIC, TOPIC)
                .setHeader(org.springframework.kafka.support.KafkaHeaders.KEY, event.orderNumber())
                .setHeader(CorrelationConstants.CORRELATION_ID_KAFKA_HEADER,
                        correlationId != null ? correlationId : "")
                .build();
        kafkaTemplate.send(message);
        log.info("Published OrderPlacedEvent for order {} to topic {}", event.orderNumber(), TOPIC);
    }
}
