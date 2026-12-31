package com.peaffee.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.peaffee.config.PaypalProperties;
import com.peaffee.dto.payment.CaptureRequest;
import com.peaffee.entity.Order;
import com.peaffee.exception.ApiException;
import com.peaffee.repository.OrderRepository;
import com.peaffee.service.PaymentService;
import com.peaffee.service.PaypalService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);
    private static final String CONFIRMING = "Your payment is being confirmed. Please do not pay again.";
    private static final Set<String> DECLINED = Set.of("DECLINED", "DENIED", "FAILED");

    private final PaypalService paypalService;
    private final PaymentService paymentService;
    private final OrderRepository orderRepository;
    private final PaypalProperties paypal;
    private final ObjectMapper objectMapper;

    public PaymentController(PaypalService paypalService, PaymentService paymentService,
                             OrderRepository orderRepository, PaypalProperties paypal,
                             ObjectMapper objectMapper) {
        this.paypalService = paypalService;
        this.paymentService = paymentService;
        this.orderRepository = orderRepository;
        this.paypal = paypal;
        this.objectMapper = objectMapper;
    }

    public record CreateOrderReq(@NotNull Long orderId) {}

    @PostMapping("/paypal/create-order")
    public Map<String, Object> createPayPalOrder(@Valid @RequestBody CreateOrderReq req) {
        Order order = orderRepository.findById(req.orderId())
                .orElseThrow(() -> ApiException.notFound("Order not found"));
        // An existing PayPal approval (including an express checkout) must never be replaced by id.
        if (order.getPaymentStatus() != Order.PaymentStatus.pending || order.isStockReserved()
                || order.getPaypalOrderId() != null) {
            throw ApiException.badRequest("Order is not payable");
        }
        Map<String, Object> created = paypalService.createOrder(order, null, false);
        if (created == null || !(created.get("id") instanceof String id) || id.isBlank()) {
            throw ApiException.serviceUnavailable("Could not start PayPal checkout");
        }
        paymentService.bindPaypalOrder(order.getOrderNo(), order.getPaypalOrderId(), id);
        return Map.of("paypal_order_id", id);
    }

    @PostMapping("/paypal/capture")
    public Map<String, Object> capture(@Valid @RequestBody CaptureRequest req) {
        Order order = matchingOrder(req);
        if (order.getPaymentStatus() == Order.PaymentStatus.paid) return result(order);
        // No database lock is held across PayPal calls. A repeated approval only checks the first attempt.
        Order checked = null;
        if (paymentService.reserveStock(order.getOrderNo(), order.getPaypalOrderId())) {
            checked = applyCapture(order, tryCapture(order));
        }
        if (checked == null) checked = checkStatus(req);
        // Older checkout clients interpret any 2xx capture response as paid.
        if (checked.getPaymentStatus() != Order.PaymentStatus.paid) {
            throw ApiException.serviceUnavailable(CONFIRMING);
        }
        return result(checked);
    }

    /** The buyer can check an interrupted approval without authorizing a second charge. */
    @PostMapping("/paypal/status")
    public Map<String, Object> status(@Valid @RequestBody CaptureRequest req) {
        return result(checkStatus(req));
    }

    private Order matchingOrder(CaptureRequest req) {
        Order order = orderRepository.findByOrderNo(req.orderNo().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> ApiException.notFound("Order not found"));
        if (!req.paypalOrderId().equals(order.getPaypalOrderId())) {
            throw ApiException.badRequest("PayPal order id does not match");
        }
        return order;
    }

    private static Map<String, Object> result(Order order) {
        return Map.of("ok", order.getPaymentStatus() == Order.PaymentStatus.paid,
                "order_no", order.getOrderNo(), "payment_status", order.getPaymentStatus().name(),
                "order_status", order.getOrderStatus().name(), "requires_shipping", order.isRequiresShipping(),
                "can_retry", order.getPaymentStatus() == Order.PaymentStatus.pending && !order.isStockReserved());
    }

    private Order checkStatus(CaptureRequest req) {
        Order order = matchingOrder(req);
        if (order.getPaymentStatus() != Order.PaymentStatus.pending || !order.isStockReserved()) return order;
        Map<String, Object> details;
        try {
            details = paypalService.getOrder(order.getPaypalOrderId());
        } catch (RestClientException | ApiException e) {
            log.warn("PayPal lookup unavailable for {} ({})", order.getOrderNo(), e.getClass().getSimpleName());
            return matchingOrder(req); // the webhook may have arrived meanwhile
        }
        Order paid = applyCapture(order, details);
        return paid != null ? paid : matchingOrder(req);
    }

    private Map<String, Object> tryCapture(Order order) {
        try {
            return paypalService.capture(order.getPaypalOrderId());
        } catch (HttpClientErrorException e) {
            int code = e.getStatusCode().value();
            String body = e.getResponseBodyAsString();
            if (code == 408 || code == 409 || code == 429 || body.contains("ORDER_ALREADY_CAPTURED")
                    || body.contains("PREVIOUS_REQUEST_IN_PROGRESS")) {
                return null;
            }
            log.warn("PayPal refused capture for {} (HTTP {})", order.getOrderNo(), code);
            throw decline(order);
        } catch (ApiException e) { // PayPal not configured: nothing was sent
            paymentService.releaseStock(order.getOrderNo(), order.getPaypalOrderId());
            throw e;
        } catch (RestClientException e) {
            log.warn("PayPal capture outcome unknown for {} ({})", order.getOrderNo(), e.getClass().getSimpleName());
            return null;
        }
    }

    /** Both capture and GET must prove the same single, full payment. Null means still unconfirmed. */
    private Order applyCapture(Order order, Map<String, Object> data) {
        if (data == null || data.get("id") == null) return null;
        if (!order.getPaypalOrderId().equals(data.get("id"))) {
            throw ApiException.conflict("PayPal returned a different order");
        }
        if ("VOIDED".equals(data.get("status"))) throw decline(order);
        if (!(data.get("purchase_units") instanceof List<?> units) || units.size() != 1
                || !(units.get(0) instanceof Map<?, ?> unit)) return null;
        for (String key : List.of("reference_id", "custom_id")) {
            if (unit.get(key) != null && !order.getOrderNo().equals(unit.get(key))) {
                throw ApiException.conflict("PayPal payment belongs to another order");
            }
        }
        if (!(unit.get("payments") instanceof Map<?, ?> payments)
                || !(payments.get("captures") instanceof List<?> captures) || captures.size() != 1
                || !(captures.get(0) instanceof Map<?, ?> capture)) return null;
        if (capture.get("status") instanceof String status && DECLINED.contains(status)) throw decline(order);
        if (!"COMPLETED".equals(data.get("status")) || !"COMPLETED".equals(capture.get("status"))
                || !(capture.get("id") instanceof String id) || id.isBlank()
                || !(capture.get("amount") instanceof Map<?, ?> amount)
                || amount.get("currency_code") == null || amount.get("value") == null) return null;
        if (!isFullPayment(order, amount)) {
            throw ApiException.conflict("Payment amount does not match order total");
        }
        return paymentService.finalizeOrderPayment(order.getOrderNo(), order.getPaypalOrderId(), id);
    }

    private ApiException decline(Order order) {
        paymentService.releaseStock(order.getOrderNo(), order.getPaypalOrderId());
        return ApiException.badRequest("Payment was declined. Please try another payment method.");
    }

    /** PayPal webhook — reads the verbatim request body (signature is over exact bytes). */
    @PostMapping("/paypal/webhook")
    public ResponseEntity<Map<String, Object>> webhook(HttpServletRequest request) throws IOException {
        Map<String, String> headers = new HashMap<>();
        Enumeration<String> names = request.getHeaderNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            headers.put(name.toLowerCase(), request.getHeader(name));
        }
        String rawBody = new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

        if (paypal.webhookId() == null || paypal.webhookId().isBlank()) {
            return ResponseEntity.ok(Map.of("received", true));
        }
        boolean valid;
        try {
            valid = paypalService.verifyWebhook(headers, rawBody);
        } catch (Exception e) {
            // Could not verify (PayPal unreachable, bad credentials…): non-2xx makes PayPal redeliver.
            log.error("PayPal webhook verification request failed", e);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "Webhook verification unavailable"));
        }
        if (!valid) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid webhook signature"));
        }

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> event = objectMapper.readValue(rawBody, Map.class);
            boolean completed = "PAYMENT.CAPTURE.COMPLETED".equals(event.get("event_type"));
            boolean denied = "PAYMENT.CAPTURE.DENIED".equals(event.get("event_type"))
                    || "PAYMENT.CAPTURE.DECLINED".equals(event.get("event_type"));
            if (completed || denied) {
                @SuppressWarnings("unchecked")
                Map<String, Object> resource = (Map<String, Object>) event.get("resource");
                if (resource != null) {
                    try {
                        applyWebhook(resource, denied);
                    } catch (ApiException e) {
                        // Redelivery cannot fix this (unknown order, no stock left…): needs a manual look.
                        log.error("PayPal webhook {} could not be applied to capture {}", event.get("event_type"), resource.get("id"), e);
                    } catch (RuntimeException e) {
                        // Possibly temporary (e.g. database down): have PayPal redeliver; both calls are idempotent.
                        log.error("PayPal webhook {} failed for capture {}; asking for redelivery", event.get("event_type"), resource.get("id"), e);
                        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                                .body(Map.of("error", "Webhook could not be processed"));
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return ResponseEntity.ok(Map.of("received", true));
    }

    /**
     * The signature only proves PayPal sent the event. The client id is public, so a buyer can create a
     * PayPal order in the browser with any amount or payee and our order number: check it is the payment we asked for.
     */
    private void applyWebhook(Map<String, Object> capture, boolean denied) {
        Object related = relatedOrderId(capture);
        Order order;
        if (capture.get("custom_id") instanceof String no && no.startsWith("PF-")) {
            order = orderRepository.findByOrderNo(no).orElseThrow(() -> ApiException.notFound("Order not found"));
        } else if (related instanceof String id && capture.get("custom_id") == null) {
            order = orderRepository.findByPaypalOrderId(id).orElseThrow(() -> ApiException.notFound("Order not found"));
        } else {
            return;
        }
        String paypalId = order.getPaypalOrderId();
        if (paypalId == null || (related != null && !related.equals(paypalId))) {
            throw ApiException.conflict("Payment belongs to another PayPal order");
        }
        if (!denied && (!isFullPayment(order, capture.get("amount")) || !(capture.get("id") instanceof String id)
                || id.isBlank() || (capture.get("status") != null && !"COMPLETED".equals(capture.get("status"))))) {
            throw ApiException.conflict("Invalid PayPal capture details");
        }
        if (related == null) {
            // A custom_id alone does not prove which PayPal order was captured or denied.
            if (applyCapture(order, paypalService.getOrder(paypalId)) == null) {
                throw new IllegalStateException("PayPal order details are not yet available");
            }
        } else if (denied) {
            paymentService.releaseStock(order.getOrderNo(), paypalId);
        } else {
            paymentService.finalizeOrderPayment(order.getOrderNo(), paypalId, (String) capture.get("id"));
        }
    }

    /** PayPal shape: supplementary_data.related_ids.order_id; null when PayPal leaves it out. */
    private static Object relatedOrderId(Map<String, Object> capture) {
        return capture.get("supplementary_data") instanceof Map<?, ?> data
                && data.get("related_ids") instanceof Map<?, ?> ids ? ids.get("order_id") : null;
    }

    /** True only for exactly the order total in the order's currency; amount is PayPal's {currency_code, value}. */
    private static boolean isFullPayment(Order order, Object amount) {
        if (!(amount instanceof Map<?, ?> money) || !order.getCurrency().equals(money.get("currency_code"))) {
            return false;
        }
        try {
            BigDecimal paid = new BigDecimal(String.valueOf(money.get("value")));
            return paid.compareTo(BigDecimal.valueOf(order.getTotalCents(), 2)) == 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
