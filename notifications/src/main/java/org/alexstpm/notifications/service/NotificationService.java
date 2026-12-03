package org.alexstpm.notifications.service;

import lombok.RequiredArgsConstructor;
import org.alexstpm.notifications.dto.ShipmentEvent;
import org.alexstpm.notifications.model.Notification;
import org.alexstpm.notifications.model.ProcessedEvent;
import org.alexstpm.notifications.repository.NotificationRepository;
import org.alexstpm.notifications.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {
    public static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final ProcessedEventRepository processedEventRepository;

    @Transactional
    public void sendNotification(ShipmentEvent event) {
        if (processedEventRepository.existsById(event.eventId())) {
            log.info("Event with id = {} already processed", event.eventId());
            return;
        }
        Notification notification = new Notification();
        notification.setUserId(event.userId());
        notification.setOrderId(event.orderId());
        Notification saved = notificationRepository.save(notification);
        ProcessedEvent processedEvent = new ProcessedEvent();
        processedEvent.setEventId(event.eventId());
        processedEventRepository.save(processedEvent);
        log.info("Notification sent, orderId = {}, userId = {}, notificationId = {}", saved.getOrderId(), saved.getUserId(), saved.getId());
    }
}
