package org.alexstpm.notifications.kafka;

import lombok.RequiredArgsConstructor;
import org.alexstpm.notifications.dto.ShipmentEvent;
import org.alexstpm.notifications.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationEventConsumer {
    private final NotificationService notificationService;

    @KafkaListener(topics = "sent_orders")
    public void sendNotification(ShipmentEvent event) {
        notificationService.sendNotification(event);
    }
}
