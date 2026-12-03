package org.alexstpm.shipping.kafka;

import lombok.RequiredArgsConstructor;
import org.alexstpm.shipping.dto.ShipmentEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
@RequiredArgsConstructor
public class ShipmentEventProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendShipmentEvent(ShipmentEvent event) {
        try {
            kafkaTemplate.send("sent_orders", event.orderId().toString(), event)
                    .get(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while publishing shipment event", e);
        } catch (ExecutionException | TimeoutException e) {
            throw new IllegalStateException("Cannot publish shipment event", e);
        }
    }
}
