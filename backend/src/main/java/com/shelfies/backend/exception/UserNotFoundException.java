package com.shelfies.backend.exception;

// Thrown when a user id/username does not exist (returns 404 instead of 500)
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
