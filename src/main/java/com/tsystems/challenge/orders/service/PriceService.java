package com.tsystems.challenge.orders.service;

import java.math.BigDecimal;

public interface PriceService {
    BigDecimal priceFor(String productId, String country, String currency);
}
