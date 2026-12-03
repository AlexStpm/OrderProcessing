package org.alexstpm.orders.kafka;

import lombok.RequiredArgsConstructor;
import org.alexstpm.orders.dto.PaymentCompletedEvent;
import org.alexstpm.orders.dto.ShipmentEvent;
import org.alexstpm.orders.model.OrderStatus;
import org.alexstpm.orders.service.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderEventConsumer {
    private final OrderService orderService;

    @KafkaListener(topics = "payed_orders")
    public void paid(PaymentCompletedEvent event){
        orderService.updateStatus(event.orderId(), OrderStatus.PAID);
    }

    @KafkaListener(topics = "sent_orders")
    public void shipped(ShipmentEvent event){
        orderService.updateStatus(event.orderId(), OrderStatus.SHIPPED);
    }
}
