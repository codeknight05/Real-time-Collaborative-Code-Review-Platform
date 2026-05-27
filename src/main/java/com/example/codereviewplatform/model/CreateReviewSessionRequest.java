package com.example.codereviewplatform.model;

import jakarta.validation.constraints.NotBlank;

public record CreateReviewSessionRequest(
        @NotBlank String title,
        @NotBlank String repository,
        @NotBlank String branch,
        @NotBlank String creator
) {
}
