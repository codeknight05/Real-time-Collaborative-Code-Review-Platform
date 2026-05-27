package com.example.codereviewplatform.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateCommentRequest(
        @NotBlank String userName,
        @NotBlank String filePath,
        @Min(1) int lineNumber,
        @NotBlank String body
) {
}
