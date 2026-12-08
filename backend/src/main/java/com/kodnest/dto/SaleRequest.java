package com.kodnest.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SaleRequest(
        @NotNull(message = "Choose a product to sell") Long itemId,
        @Positive(message = "Sale quantity must be at least one") int quantity,
        @Size(max = 120, message = "Sale note must be 120 characters or fewer") String note
) {
}
