package com.example.notifier.domain;

import java.math.BigDecimal;

public record PriceSignal(String itemType, BigDecimal price) {
}
