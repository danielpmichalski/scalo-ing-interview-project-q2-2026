package com.example.notifier.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PriceSignalRequest(
        @NotBlank String itemType,
        @NotBlank @Pattern(regexp = "^\\d+(\\.\\d{1,2})?$",
                message = "price must be a positive number with up to 2 decimal places") String price
) {}
