package com.example.codereviewplatform.model;

import jakarta.validation.constraints.NotBlank;

public record JoinSessionRequest(@NotBlank String userName) {
}
