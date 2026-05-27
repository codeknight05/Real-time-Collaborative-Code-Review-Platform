package com.example.codereviewplatform.model;

public record WebSocketServerMessage(
        String type,
        String message,
        ReviewSessionView session,
        ReviewCommentView comment
) {
}
