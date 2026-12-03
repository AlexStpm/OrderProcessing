package org.alexstpm.notifications.dto;

import java.util.UUID;

public record ShipmentEvent(
        UUID eventId,
        Long shipmentId,
        Long userId,
        Long orderId
) {
}
