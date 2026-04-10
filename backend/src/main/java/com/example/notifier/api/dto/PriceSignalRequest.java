package com.example.notifier.api.dto;

import jakarta.validation.constraints.NotBlank;

public record PriceSignalRequest(
        @NotBlank String itemType,
        @NotBlank String price
) {}
