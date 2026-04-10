package com.example.notifier.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record TemplateRequest(
        @NotBlank String name,
        @NotBlank String subject,
        @NotBlank String body,
        boolean active,
        @NotEmpty @Valid List<RecipientDto> recipients,
        @NotEmpty @Valid List<RuleDto> rules
) {}
