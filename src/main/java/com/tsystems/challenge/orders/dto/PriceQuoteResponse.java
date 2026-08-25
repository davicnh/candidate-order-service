package com.tsystems.challenge.orders.dto;

import java.time.Instant;

public record PriceQuoteResponse(
        String quoteId,
        String productId,
        String country,
        String amount,
        String currency,
        Instant validUntil
) {
}
