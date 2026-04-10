package com.example.notifier.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record TemplateRequest(
        @NotBlank String name,
        @NotBlank String subject,
        @NotBlank String body,
        boolean active,
        @Valid List<RecipientDto> recipients,
        @Valid List<RuleDto> rules
) {}
