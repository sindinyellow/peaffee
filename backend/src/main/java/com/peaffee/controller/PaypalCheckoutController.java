package com.peaffee.controller;

import com.peaffee.security.CurrentUser;
import com.peaffee.service.PaypalCheckoutService;
import com.peaffee.service.PaypalCheckoutService.Approval;
import com.peaffee.service.PaypalCheckoutService.Confirm;
import com.peaffee.service.PaypalCheckoutService.Start;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments/paypal")
public class PaypalCheckoutController {
    private final PaypalCheckoutService checkout;

    public PaypalCheckoutController(PaypalCheckoutService checkout) {
        this.checkout = checkout;
    }

    @PostMapping("/checkout")
    public Approval start(@Valid @RequestBody Start body) {
        return checkout.start(body, CurrentUser.id());
    }

    @PostMapping("/review")
    public PaypalCheckoutService.Review review(@Valid @RequestBody Approval body) {
        return checkout.review(body, CurrentUser.id());
    }

    /** Persist the reviewed order. Only the existing capture endpoint may request funds. */
    @PostMapping("/prepare")
    public PaypalCheckoutService.Prepared prepare(@Valid @RequestBody Confirm body) {
        return checkout.prepare(body, CurrentUser.id());
    }
}
