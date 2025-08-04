package com.fintech.converter.exception;
public class ConversionException extends ApiException {
    public ConversionException(String message) {
        super(message, "CONVERSION_ERROR", 400);
    }
}