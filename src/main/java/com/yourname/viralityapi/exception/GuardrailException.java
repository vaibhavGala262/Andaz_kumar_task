package com.yourname.viralityapi.exception;

import lombok.Getter;

import java.util.Map;

@Getter
public class GuardrailException extends RuntimeException {
    
    private final transient Map<String, Object> errorDetails;

    public GuardrailException(String message, Map<String, Object> errorDetails) {
        super(message);
        this.errorDetails = errorDetails;
    }
}
