package com.tsystems.challenge.orders.service;

public class PricingTemporaryException extends RuntimeException {

    public PricingTemporaryException(String message) {
        super(message);
    }

    public PricingTemporaryException (String message, Throwable cause) {
        super(message, cause);
    }
}
