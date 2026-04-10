package com.example.notifier.api.dto;

import com.example.notifier.domain.RuleOperator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RuleDto(
        String id,
        @NotNull RuleOperator operator,
        @NotBlank String operand
) {}
