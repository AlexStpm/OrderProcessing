package org.alexstpm.shipping.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentCompletedEvent(
        UUID eventId,
        Long paymentId,
        Long userId,
        Long orderId,
        String currency,
        BigDecimal totalAmount
) {
}
