package com.example.notifier.api;

import com.example.notifier.api.dto.PriceSignalRequest;
import com.example.notifier.domain.PriceSignal;
import com.example.notifier.service.PriceSignalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PriceSignalController {

    private final PriceSignalService priceSignalService;

    @PostMapping("/new-price")
    public ResponseEntity<Void> newPrice(@RequestBody @Valid PriceSignalRequest request) {
        BigDecimal price;
        try {
            price = new BigDecimal(request.price());
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().build();
        }
        priceSignalService.process(new PriceSignal(request.itemType(), price));
        return ResponseEntity.ok().build();
    }
}
