package com.fintech.converter.exception;
public class ExchangeRateNotFoundException extends ApiException {
    public ExchangeRateNotFoundException(String message) {
        super(message, "RATE_NOT_FOUND", 404);
    }
}