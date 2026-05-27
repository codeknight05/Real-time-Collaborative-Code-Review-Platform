package com.example.codereviewplatform.model;

import java.time.Instant;
import java.util.List;

public record ReviewSessionView(
        String id,
        String title,
        String repository,
        String branch,
        Instant createdAt,
        List<String> participants,
        List<ReviewCommentView> comments
) {
}
