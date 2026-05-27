package com.example.codereviewplatform.model;

public record WebSocketClientMessage(
        String type,
        String sessionId,
        String userName,
        String filePath,
        Integer lineNumber,
        String body
) {
}
