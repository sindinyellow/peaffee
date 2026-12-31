package com.peaffee.dto.order;

import com.peaffee.entity.Order;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateOrderRequest(
        @NotNull Order.PaymentMethod paymentMethod,
        @Valid @NotNull CustomerRequest customer,
        @Valid @NotNull @Size(min = 1, max = 50) List<@NotNull OrderItemRequest> items,
        @Size(max = 60) String promoCode
) {
    public record CustomerRequest(
            @Size(max = 120) String name,
            @NotBlank @Size(max = 254) @jakarta.validation.constraints.Email String email,
            @Size(max = 120) String country,
            @Size(max = 500) String address
    ) {}
}
