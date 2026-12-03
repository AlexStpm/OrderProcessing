package org.alexstpm.shipping.kafka;

import lombok.RequiredArgsConstructor;
import org.alexstpm.shipping.dto.PaymentCompletedEvent;
import org.alexstpm.shipping.service.ShipmentService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class ShipmentEventConsumer {

    private final ShipmentService shipmentService;

    @KafkaListener(topics = "payed_orders")
    public void processShipping(PaymentCompletedEvent event) {
        shipmentService.processShipping(event);
    }
}
