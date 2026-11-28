package com.shelfies.backend.exception;

// Thrown when the AI model finds no product in the image
public class NoProductDetectedException extends RuntimeException {
    public NoProductDetectedException(String message) {
        super(message);
    }
}
