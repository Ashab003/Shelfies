package com.shelfies.backend.exception;

// Thrown when the Python AI service is down or fails while processing
public class AIServiceException extends RuntimeException {
    public AIServiceException(String message) {
        super(message);
    }
}
