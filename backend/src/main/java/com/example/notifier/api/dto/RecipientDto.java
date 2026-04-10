package com.example.notifier.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RecipientDto(
        String id,
        @NotBlank @Email String email
) {}
