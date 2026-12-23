package com.peaffee.service;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PromoService {

    private static final Map<String, Integer> PROMO_RULES = Map.of(
            "WELCOME10", 10,
            "PEAFFEE20", 20
    );

    public PromoValidationResult validate(String code, int subtotalCents) {
        if (code == null || code.isBlank()) {
            return new PromoValidationResult(false, null, 0, 0, subtotalCents, "Promo code cannot be empty");
        }
        String normalized = code.trim().toUpperCase();
        Integer percent = PROMO_RULES.get(normalized);
        if (percent == null) {
            return new PromoValidationResult(false, normalized, 0, 0, subtotalCents, "Invalid promo code");
        }
        int discountCents = calculateDiscount(normalized, subtotalCents);
        int finalTotal = Math.max(0, subtotalCents - discountCents);
        return new PromoValidationResult(true, normalized, percent, discountCents, finalTotal, "Promo applied successfully");
    }

    public int calculateDiscount(String code, int subtotalCents) {
        if (code == null || code.isBlank() || subtotalCents <= 0) {
            return 0;
        }
        String normalized = code.trim().toUpperCase();
        Integer percent = PROMO_RULES.get(normalized);
        if (percent == null) {
            return 0;
        }
        return Math.round(subtotalCents * (percent / 100.0f));
    }

    public record PromoValidationResult(
            boolean valid,
            String code,
            int discountPercent,
            int discountCents,
            int finalTotalCents,
            String message
    ) {}
}
