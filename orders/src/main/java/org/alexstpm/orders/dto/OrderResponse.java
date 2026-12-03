package org.alexstpm.orders.dto;

import java.math.BigDecimal;

public record OrderResponse(
        Long orderId,
        Long userId,
        Long itemId,
        String currency,
        BigDecimal totalAmount,
        String status
) {
}
