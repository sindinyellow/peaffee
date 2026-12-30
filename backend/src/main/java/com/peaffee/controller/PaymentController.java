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

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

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
        if (order.getPaymentStatus() != Order.PaymentStatus.pending) {
            throw ApiException.badRequest("Order is not payable");
        }
        Map<String, Object> created = paypalService.createOrder(order.getOrderNo(), order.getTotalCents(), order.getCurrency());
        order.setPaypalOrderId((String) created.get("id"));
        orderRepository.save(order);
        return Map.of("paypal_order_id", created.get("id"));
    }

    @PostMapping("/paypal/capture")
    public Map<String, Object> capture(@Valid @RequestBody CaptureRequest req) {
        Order order = orderRepository.findByOrderNo(req.orderNo().toUpperCase())
                .orElseThrow(() -> ApiException.notFound("Order not found"));
        if (order.getPaypalOrderId() == null || !order.getPaypalOrderId().equals(req.paypalOrderId())) {
            throw ApiException.badRequest("PayPal order id does not match");
        }

        // Hold the stock first: a sold-out order fails here, before any money moves.
        paymentService.reserveStock(order.getOrderNo());
        Map<String, Object> data = captureOrRelease(order.getOrderNo(), req.paypalOrderId());
        @SuppressWarnings("unchecked")
        var purchaseUnits = (java.util.List<Map<String, Object>>) data.get("purchase_units");
        Map<String, Object> purchaseUnit = purchaseUnits == null || purchaseUnits.isEmpty() ? Map.of() : purchaseUnits.get(0);
        // PayPal shape: purchase_units[0].payments.captures[0]
        @SuppressWarnings("unchecked")
        Map<String, Object> payments = (Map<String, Object>) purchaseUnit.get("payments");
        @SuppressWarnings("unchecked")
        var captures = payments == null ? null : (java.util.List<Map<String, Object>>) payments.get("captures");
        Map<String, Object> captureObj = captures == null || captures.isEmpty() ? Map.of() : captures.get(0);

        // The order can be COMPLETED while the capture itself is still PENDING (e.g. under review);
        // in that case the webhook finalizes the order once the money arrives.
        if (!"COMPLETED".equals(data.get("status")) || !"COMPLETED".equals(captureObj.get("status"))) {
            Object status = captureObj.getOrDefault("status", data.get("status"));
            if ("DECLINED".equals(status) || "FAILED".equals(status)) {
                paymentService.releaseStock(order.getOrderNo());
            }
            throw ApiException.badRequest("Payment was not completed (" + status + ")");
        }
        if (!isFullPayment(order, captureObj.get("amount"))) {
            throw ApiException.badRequest("Payment amount does not match order total");
        }

        Order finalized = paymentService.finalizeOrderPayment(
                order.getOrderNo(), order.getPaypalOrderId(), (String) captureObj.get("id"));
        Map<String, Object> resp = new HashMap<>();
        resp.put("ok", true);
        resp.put("order_no", order.getOrderNo());
        resp.put("payment_status", finalized.getPaymentStatus().name());
        resp.put("order_status", finalized.getOrderStatus().name());
        return resp;
    }

    /**
     * Capture, returning the stock only when PayPal definitely refused. On timeouts / 5xx the money may
     * have been taken, so the stock stays reserved until a retry, the webhook or an admin cancel settles it.
     */
    private Map<String, Object> captureOrRelease(String orderNo, String paypalOrderId) {
        try {
            return paypalService.capture(paypalOrderId);
        } catch (HttpClientErrorException e) {
            if (e.getResponseBodyAsString().contains("ORDER_ALREADY_CAPTURED")) {
                throw ApiException.conflict("Payment already received and is being confirmed");
            }
            log.warn("PayPal refused capture for {}: {}", orderNo, e.getMessage());
            paymentService.releaseStock(orderNo);
            throw ApiException.badRequest("Payment was declined. Please try another payment method.");
        } catch (ApiException e) { // PayPal not configured: nothing was sent
            paymentService.releaseStock(orderNo);
            throw e;
        } catch (RuntimeException e) {
            log.error("PayPal capture outcome unknown for {}; stock stays reserved", orderNo, e);
            throw e;
        }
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
                Object customId = resource == null ? null : resource.get("custom_id");
                if (customId instanceof String orderNo && orderNo.startsWith("PF-")) {
                    try {
                        if (denied) {
                            paymentService.releaseStock(orderNo);
                        } else {
                            confirmFromWebhook(orderNo, resource);
                        }
                    } catch (ApiException e) {
                        // Redelivery cannot fix this (unknown order, no stock left…): needs a manual look.
                        log.error("PayPal webhook {} could not be applied to {}", event.get("event_type"), orderNo, e);
                    } catch (RuntimeException e) {
                        // Possibly temporary (e.g. database down): have PayPal redeliver; both calls are idempotent.
                        log.error("PayPal webhook {} failed for {}; asking for redelivery", event.get("event_type"), orderNo, e);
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
    private void confirmFromWebhook(String orderNo, Map<String, Object> capture) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> ApiException.notFound("Order not found"));
        if (!isFullPayment(order, capture.get("amount"))) {
            throw ApiException.conflict("Payment amount does not match order total: " + capture.get("amount"));
        }
        Object paypalOrderId = relatedOrderId(capture);
        if (paypalOrderId != null && !paypalOrderId.equals(order.getPaypalOrderId())) {
            throw ApiException.conflict("Payment belongs to another PayPal order: " + paypalOrderId);
        }
        paymentService.finalizeOrderPayment(orderNo, null,
                capture.get("id") == null ? null : String.valueOf(capture.get("id")));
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
