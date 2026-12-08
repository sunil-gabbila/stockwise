package com.kodnest.dto;

import java.time.Instant;

public record SaleResponse(
        Long id,
        Long itemId,
        String itemName,
        int quantity,
        String note,
        Instant createdAt
) {
}
