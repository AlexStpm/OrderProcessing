package org.alexstpm.payment.service;

import lombok.RequiredArgsConstructor;
import org.alexstpm.payment.dto.OrderCreatedEvent;
import org.alexstpm.payment.dto.PaymentCompletedEvent;
import org.alexstpm.payment.kafka.PaymentEventProducer;
import org.alexstpm.payment.model.Payment;
import org.alexstpm.payment.model.ProcessedEvent;
import org.alexstpm.payment.repository.PaymentRepository;
import org.alexstpm.payment.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {
    public static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final PaymentEventProducer paymentEventProducer;

    @Transactional
    public void processPayment(OrderCreatedEvent event) {
        if (processedEventRepository.existsById(event.eventId())) {
            log.info("Event with id = {} already processed", event.eventId());
            return;
        }
        Payment payment = new Payment();
        payment.setOrderId(event.orderId());
        payment.setUserId(event.userId());
        payment.setCurrency(event.currency());
        payment.setTotalAmount(event.totalAmount());
        payment.setStatus("COMPLETED");
        Payment saved = paymentRepository.save(payment);
        paymentEventProducer.sendPaymentCompleted(new PaymentCompletedEvent(
                UUID.randomUUID(),
                saved.getId(),
                saved.getUserId(),
                saved.getOrderId(),
                saved.getCurrency(),
                saved.getTotalAmount()
        ));
        ProcessedEvent processedEvent = new ProcessedEvent();
        processedEvent.setEventId(event.eventId());
        processedEventRepository.save(processedEvent);
        log.info("Payment completed, orderId = {}, paymentId = {}", saved.getOrderId(), saved.getId());
    }
}
