package org.alexstpm.shipping.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ShipmentEvent(
        UUID eventId,
        Long shipmentId,
        Long userId,
        Long orderId
) {
}
