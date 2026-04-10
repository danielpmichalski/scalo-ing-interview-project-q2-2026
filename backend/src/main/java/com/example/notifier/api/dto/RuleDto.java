package com.example.notifier.api.dto;

import com.example.notifier.domain.RuleOperator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record RuleDto(
        String id,
        @NotNull RuleOperator operator,
        @NotBlank
        @Pattern(
            regexp = "^(gold|silver|platinum|\\d+(\\.\\d{1,2})?)$",
            message = "operand must be a metal name (gold/silver/platinum) or a number with up to 2 decimal places"
        )
        String operand
) {}
