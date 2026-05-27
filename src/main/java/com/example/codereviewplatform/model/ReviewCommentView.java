package com.example.codereviewplatform.model;

import java.time.Instant;

public record ReviewCommentView(
        String id,
        String sessionId,
        String userName,
        String filePath,
        int lineNumber,
        String body,
        Instant createdAt
) {
}
