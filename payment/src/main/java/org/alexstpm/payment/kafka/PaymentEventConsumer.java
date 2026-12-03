package org.alexstpm.payment.kafka;

import lombok.RequiredArgsConstructor;
import org.alexstpm.payment.dto.OrderCreatedEvent;
import org.alexstpm.payment.service.PaymentService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentEventConsumer {

    private final PaymentService paymentService;

    @KafkaListener(topics = "new_orders")
    public void processPayment(OrderCreatedEvent event) {
        paymentService.processPayment(event);
    }
}
