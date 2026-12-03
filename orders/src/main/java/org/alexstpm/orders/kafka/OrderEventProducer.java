package org.alexstpm.orders.kafka;

import lombok.RequiredArgsConstructor;
import org.alexstpm.orders.dto.OrderCreatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
@RequiredArgsConstructor
public class OrderEventProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendCreatedOrder(OrderCreatedEvent orderCreatedEvent) {
        try {
            kafkaTemplate.send("new_orders", orderCreatedEvent.orderId().toString(), orderCreatedEvent)
                    .get(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while publishing create order event", e);
        } catch (ExecutionException | TimeoutException e) {
            throw new IllegalStateException("Cannot publish create order event", e);
        }
    }
}
