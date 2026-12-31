package com.peaffee.service;

import com.peaffee.dto.order.OrderItemRequest;
import com.peaffee.dto.payment.ShippingAddress;
import com.peaffee.entity.Order;
import com.peaffee.exception.ApiException;
import com.peaffee.repository.OrderRepository;
import com.peaffee.repository.PaypalCheckoutRepository;
import com.peaffee.repository.PaypalCheckoutRepository.Cart;
import com.peaffee.repository.PaypalCheckoutRepository.Checkout;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
public class PaypalCheckoutService {
    private final PaypalService paypal;
    private final OrderService orderService;
    private final OrderRepository orders;
    private final PaypalCheckoutRepository checkouts;
    private final TransactionTemplate transactions;

    public PaypalCheckoutService(PaypalService paypal, OrderService orderService, OrderRepository orders,
                                 PaypalCheckoutRepository checkouts, TransactionTemplate transactions) {
        this.paypal = paypal;
        this.orderService = orderService;
        this.orders = orders;
        this.checkouts = checkouts;
        this.transactions = transactions;
    }

    public record Start(@NotNull @Valid @Size(min = 1, max = 50) List<@NotNull OrderItemRequest> items,
                        @Size(max = 60) String promoCode, @Positive int expectedTotalCents,
                        @Valid ShippingAddress shipping) {}
    public record Approval(@NotNull UUID checkoutKey, @NotBlank @Size(max = 64) String paypalOrderId) {}
    public record Review(int totalCents, boolean requiresShipping, boolean shippingComplete,
                         String email, ShippingAddress shipping) {}
    public record Confirm(@Valid @NotNull Approval approval, @NotBlank @Email @Size(max = 254) String email,
                          @Valid ShippingAddress shipping) {}
    public record Prepared(String orderNo, String paypalOrderId, boolean requiresShipping) {}

    public Approval start(Start request, Long userId) {
        Order quote = orderService.quote(request.items(), request.promoCode(), userId);
        if (quote.getTotalCents() != request.expectedTotalCents()) throw changedCart();
        Map<String, Object> created;
        try {
            created = paypal.createOrder(quote, request.shipping(), true);
        } catch (RestClientException e) {
            throw ApiException.serviceUnavailable("Could not start PayPal checkout");
        }
        if (created == null || !(created.get("id") instanceof String id) || id.isBlank()) {
            throw ApiException.serviceUnavailable("Could not start PayPal checkout");
        }
        return new Approval(checkouts.save(quote, id), id);
    }

    public Review review(Approval approval, Long userId) {
        return approvedDetails(checkouts.get(approval.checkoutKey(), approval.paypalOrderId(), userId, false));
    }

    public Prepared prepare(Confirm request, Long userId) {
        Approval approval = request.approval();
        // Recheck outside any database lock. The browser may confirm a displayed address, never replace it.
        Review review = review(approval, userId);
        if (review.requiresShipping() && (!review.shippingComplete() || !review.shipping().equals(request.shipping()))) {
            throw ApiException.conflict("Please review your PayPal shipping address again");
        }

        return transactions.execute(tx -> {
            Checkout checkout = checkouts.get(approval.checkoutKey(), approval.paypalOrderId(), userId, true);
            Order order = orders.findByOrderNo(checkout.orderNo())
                    .orElseGet(() -> saveOrder(checkout, review, request.email()));
            // If a preparation response was lost, only the identical confirmation may be reused.
            if (!checkout.paypalId().equals(order.getPaypalOrderId())
                    || !order.getCustomerEmail().equalsIgnoreCase(request.email().strip())
                    || order.isRequiresShipping() != review.requiresShipping()
                    || (review.requiresShipping() && (!Objects.equals(order.getCustomerName(), review.shipping().name())
                        || !Objects.equals(order.getCountry(), review.shipping().countryCode())
                        || !Objects.equals(order.getShippingAddress(), review.shipping().formatted())))) {
                throw ApiException.conflict("Please restart checkout to change confirmed details");
            }
            return new Prepared(order.getOrderNo(), order.getPaypalOrderId(), order.isRequiresShipping());
        });
    }

    private Order saveOrder(Checkout checkout, Review review, String email) {
        Order order = orderService.quote(checkout.cart().items(), checkout.cart().promoCode(), checkout.userId());
        if (order.getTotalCents() != checkout.totalCents() || order.isRequiresShipping() != checkout.requiresShipping()
                || !Cart.from(order).equals(checkout.cart())) throw changedCart();
        order.setOrderNo(checkout.orderNo());
        order.setPaypalOrderId(checkout.paypalId());
        order.setCustomerEmail(email.strip().toLowerCase(Locale.ROOT));
        if (order.isRequiresShipping()) {
            ShippingAddress shipping = review.shipping();
            order.setCustomerName(shipping.name());
            order.setCountry(shipping.countryCode());
            order.setShippingAddress(shipping.formatted());
        }
        // The existing payment finalizer sends a single receipt after the payment transaction commits.
        return orders.save(order);
    }

    private Review approvedDetails(Checkout checkout) {
        Map<String, Object> details;
        try {
            details = paypal.getOrder(checkout.paypalId());
        } catch (RestClientException e) {
            throw ApiException.serviceUnavailable("Unable to read PayPal approval");
        }
        if (details == null || !checkout.paypalId().equals(details.get("id"))
                || !"APPROVED".equals(details.get("status"))
                || !(details.get("purchase_units") instanceof List<?> units) || units.size() != 1
                || !(units.get(0) instanceof Map<?, ?> unit)
                || !checkout.orderNo().equals(unit.get("reference_id"))
                || (unit.get("custom_id") != null && !checkout.orderNo().equals(unit.get("custom_id")))
                || !matchesTotal(checkout, unit.get("amount"))) {
            throw ApiException.conflict("PayPal approval does not match this checkout");
        }
        Map<?, ?> shipping = checkout.requiresShipping() ? map(unit.get("shipping")) : Map.of();
        ShippingAddress address = checkout.requiresShipping() ? ShippingAddress.fromPaypal(shipping) : null;
        String email = emailOf(shipping, map(map(details.get("payment_source")).get("paypal")), map(details.get("payer")));
        return new Review(checkout.totalCents(), checkout.requiresShipping(), address == null || address.complete(), email, address);
    }

    private static boolean matchesTotal(Checkout checkout, Object value) {
        if (!(value instanceof Map<?, ?> amount) || !"USD".equals(amount.get("currency_code"))) return false;
        try {
            return BigDecimal.valueOf(checkout.totalCents(), 2).compareTo(new BigDecimal(String.valueOf(amount.get("value")))) == 0;
        } catch (NumberFormatException invalid) {
            return false;
        }
    }

    private static String emailOf(Map<?, ?>... sources) {
        for (var source : sources) {
            if (source.get("email_address") instanceof String email && !email.isBlank()) return email.strip();
        }
        return "";
    }

    private static Map<?, ?> map(Object value) {
        return value instanceof Map<?, ?> m ? m : Map.of();
    }

    private static ApiException changedCart() {
        return ApiException.conflict("Cart or price changed. Please review your bag.");
    }
}
