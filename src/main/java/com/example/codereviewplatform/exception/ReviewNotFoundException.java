package com.example.codereviewplatform.exception;

public class ReviewNotFoundException extends RuntimeException {

    public ReviewNotFoundException(String reviewSessionId) {
        super("Review session %s was not found".formatted(reviewSessionId));
    }
}
