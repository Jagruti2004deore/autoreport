package com.autoreport.core.ingestion;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ParsedOrder(
        String orderId,
        String product,
        BigDecimal amount,
        OrderStatus status,
        LocalDate orderDate) {
}
