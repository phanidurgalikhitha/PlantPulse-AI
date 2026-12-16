package com.plantpulse.backend.service;

public class AiServiceUnavailableException extends RuntimeException {
    public AiServiceUnavailableException(Throwable cause) {
        super("AI analysis service is unavailable", cause);
    }
}
