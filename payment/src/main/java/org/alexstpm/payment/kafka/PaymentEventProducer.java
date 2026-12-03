package org.alexstpm.payment.kafka;

import lombok.RequiredArgsConstructor;
import org.alexstpm.payment.dto.PaymentCompletedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
@RequiredArgsConstructor
public class PaymentEventProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendPaymentCompleted(PaymentCompletedEvent event) {
        try {
            kafkaTemplate.send("payed_orders", event.orderId().toString(), event)
                    .get(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while publishing payment event", e);
        } catch (ExecutionException | TimeoutException e) {
            throw new IllegalStateException("Cannot publish payment event", e);
        }
    }
}