package com.kodnest.dto;

public record ProductSalesResponse(
        Long itemId,
        String itemName,
        long unitsSold
) {
}
