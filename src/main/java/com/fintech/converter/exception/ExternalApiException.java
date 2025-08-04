package com.fintech.converter.exception;

public class ExternalApiException extends ApiException {
    public ExternalApiException(String message) {
        super(message, "EXTERNAL_API_ERROR", 502);
    }
    
    public ExternalApiException(String message, Throwable cause) {
        super(message, "EXTERNAL_API_ERROR", 502);
        initCause(cause);
    }
}
