package com.portfolio.demo.notification.service;

import com.portfolio.demo.common.event.OrderPlacedEvent;
import com.portfolio.demo.notification.domain.Notification;
import com.portfolio.demo.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Notification handleOrderPlaced(OrderPlacedEvent event) {
        String message = "Order %s placed by %s for total %s"
                .formatted(event.orderNumber(), event.customerName(), event.totalAmount());
        Notification notification = new Notification(
                event.orderNumber(), event.customerName(), message, event.totalAmount());
        Notification saved = repository.save(notification);
        log.info("Notification stored for order {} -> {}", event.orderNumber(), message);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Notification> findAll() {
        return repository.findAll();
    }
}
