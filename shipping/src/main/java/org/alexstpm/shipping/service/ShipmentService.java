package org.alexstpm.shipping.service;

import lombok.RequiredArgsConstructor;
import org.alexstpm.shipping.dto.PaymentCompletedEvent;
import org.alexstpm.shipping.dto.ShipmentEvent;
import org.alexstpm.shipping.kafka.ShipmentEventProducer;
import org.alexstpm.shipping.model.ProcessedEvent;
import org.alexstpm.shipping.model.Shipment;
import org.alexstpm.shipping.repository.ProcessedEventRepository;
import org.alexstpm.shipping.repository.ShipmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShipmentService {
    public static final Logger log  = LoggerFactory.getLogger(ShipmentService.class);

    private final ShipmentRepository shipmentRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final ShipmentEventProducer shipmentEventProducer;

    @Transactional
    public void processShipping(PaymentCompletedEvent event){
        if (processedEventRepository.existsById(event.eventId())) {
            log.info("Event with id = {} already processed", event.eventId());
            return;
        }
        Shipment shipment = new Shipment();
        shipment.setOrderId(event.orderId());
        shipment.setUserId(event.userId());
        shipment.setStatus("SHIPPED");
        Shipment saved = shipmentRepository.save(shipment);
        shipmentEventProducer.sendShipmentEvent(new ShipmentEvent(
                UUID.randomUUID(),
                saved.getId(),
                saved.getUserId(),
                saved.getOrderId()
        ));
        ProcessedEvent processedEvent = new ProcessedEvent();
        processedEvent.setEventId(event.eventId());
        processedEventRepository.save(processedEvent);
        log.info("Shipment completed, orderId = {}, shipmentId = {}", saved.getOrderId(), saved.getId());
    }
}
