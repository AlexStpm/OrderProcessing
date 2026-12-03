package org.alexstpm.payment.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderCreatedEvent(
        UUID eventId,
        Long orderId,
        Long userId,
        Long itemId,
        String currency,
        BigDecimal totalAmount
) {
}
