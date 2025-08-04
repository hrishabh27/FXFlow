package com.fintech.converter.exception;
public class CurrencyNotFoundException extends ApiException {
    public CurrencyNotFoundException(String message) {
        super(message, "CURRENCY_NOT_FOUND", 404);
    }
}