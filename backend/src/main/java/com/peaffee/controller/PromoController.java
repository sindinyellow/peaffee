package com.peaffee.controller;

import com.peaffee.service.PromoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/promo")
public class PromoController {

    private final PromoService promoService;

    public PromoController(PromoService promoService) {
        this.promoService = promoService;
    }

    @GetMapping("/validate")
    public PromoService.PromoValidationResult validate(
            @RequestParam(required = false) String code,
            @RequestParam(name = "subtotal_cents", defaultValue = "0") int subtotalCents) {
        return promoService.validate(code, subtotalCents);
    }
}
