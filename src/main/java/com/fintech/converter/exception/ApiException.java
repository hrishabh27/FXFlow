package com.fintech.converter.exception;
import lombok.Getter;
@Getter

public class ApiException extends RuntimeException {
    private final String code;
    private final int status;
    public ApiException(String message) {
        this(message, "GENERIC_ERROR", 500);
    }
    public ApiException(String message, String code) {
        this(message, code, 500);
    }
    public ApiException(String message, String code, int status) {
        super(message);
        this.code = code;
        this.status = status;
    }
}