package com.peaffee.controller.admin;

import com.peaffee.dto.order.OrderItemResponse;
import com.peaffee.dto.order.OrderResponse;
import com.peaffee.entity.Order;
import com.peaffee.exception.ApiException;
import com.peaffee.repository.OrderItemRepository;
import com.peaffee.repository.OrderRepository;
import com.peaffee.service.EmailService;
import com.peaffee.service.PaymentService;
import com.peaffee.service.PaypalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private static final Logger log = LoggerFactory.getLogger(AdminOrderController.class);

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentService paymentService;
    private final EmailService emailService;
    private final PaypalService paypalService;

    public AdminOrderController(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                                PaymentService paymentService, EmailService emailService,
                                PaypalService paypalService) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.paymentService = paymentService;
        this.emailService = emailService;
        this.paypalService = paypalService;
    }

    public record StatusRequest(Order.OrderStatus orderStatus) {}

    @GetMapping
    public Map<String, Object> list(@RequestParam(required = false) String order_status,
                                    @RequestParam(required = false) String payment_status,
                                    @RequestParam(required = false) String q) {
        String pattern = (q == null || q.isBlank()) ? null : "%" + q.toLowerCase() + "%";
        List<OrderResponse> orders = orderRepository.search(
                        parseEnum(order_status, Order.OrderStatus.class),
                        parseEnum(payment_status, Order.PaymentStatus.class),
                        pattern)
                .stream().map(OrderResponse::from).toList();
        return Map.of("orders", orders);
    }

    @GetMapping("/{orderNo}")
    public Map<String, Object> detail(@PathVariable String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo.toUpperCase())
                .orElseThrow(() -> ApiException.notFound("Order not found"));
        return detailMap(order);
    }

    @PatchMapping("/{orderNo}/status")
    public Map<String, Object> patchStatus(@PathVariable String orderNo, @RequestBody StatusRequest req) {
        Order order = orderRepository.findByOrderNo(orderNo.toUpperCase())
                .orElseThrow(() -> ApiException.notFound("Order not found"));
        Order.OrderStatus target = req.orderStatus();
        if (target == null) throw ApiException.badRequest("order_status is required");

        switch (target) {
            case shipped -> {
                if (!order.isRequiresShipping()) throw ApiException.badRequest("This order does not require shipping");
                if (order.getOrderStatus() != Order.OrderStatus.confirmed) {
                    throw ApiException.badRequest("Can only ship a confirmed order");
                }
                order.setShippedAt(Instant.now());
            }
            case completed -> {
                if (order.isRequiresShipping() ? order.getOrderStatus() != Order.OrderStatus.shipped
                        : order.getOrderStatus() != Order.OrderStatus.confirmed || order.getPaymentStatus() != Order.PaymentStatus.paid) {
                    throw ApiException.badRequest("Order is not ready for completion");
                }
            }
            case cancelled -> {
                if (order.getOrderStatus() == Order.OrderStatus.completed
                        || order.getOrderStatus() == Order.OrderStatus.cancelled) {
                    throw ApiException.badRequest("Order is already final");
                }
                if (order.getPaymentStatus() != Order.PaymentStatus.paid) {
                    order.setPaymentStatus(Order.PaymentStatus.cancelled);
                }
            }
            case confirmed -> { /* direct manual confirmation */ }
        }
        order.setOrderStatus(target);
        orderRepository.save(order);
        if (target == Order.OrderStatus.cancelled) {
            paymentService.releaseStock(order.getOrderNo()); // no-op unless an unpaid order holds stock
        }
        if (target == Order.OrderStatus.shipped) {
            emailService.sendOrderShippedEmail(order);
        }
        return Map.of("order", OrderResponse.from(order));
    }

    /** Refund a paid order in full through PayPal; it is only marked refunded once PayPal accepts. */
    @PostMapping("/{orderNo}/refund")
    public Map<String, Object> refund(@PathVariable String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo.toUpperCase())
                .orElseThrow(() -> ApiException.notFound("Order not found"));
        if (order.getPaymentStatus() != Order.PaymentStatus.paid) {
            throw ApiException.badRequest("Only paid orders can be refunded");
        }
        refundThroughPaypal(order);
        return Map.of("order", OrderResponse.from(paymentService.markRefunded(order.getOrderNo())));
    }

    private void refundThroughPaypal(Order order) {
        String captureId = order.getPaypalCaptureId();
        if (captureId == null || captureId.isBlank()) {
            throw ApiException.conflict("No PayPal payment is recorded for this order; refund it in PayPal");
        }
        try {
            Object status = paypalService.refund(captureId).get("status");
            // PENDING = accepted by PayPal, money still on its way (e.g. eCheck).
            if (!"COMPLETED".equals(status) && !"PENDING".equals(status)) {
                throw ApiException.conflict("PayPal did not complete the refund (" + status + ")");
            }
        } catch (HttpClientErrorException e) {
            if (e.getResponseBodyAsString().contains("CAPTURE_FULLY_REFUNDED")) {
                return; // refunded earlier, e.g. in the PayPal dashboard or by a request that timed out
            }
            log.error("PayPal refused refund for {}: {}", order.getOrderNo(), e.getMessage());
            throw ApiException.conflict("PayPal refused the refund; check the payment in PayPal");
        } catch (RestClientException e) {
            log.error("PayPal refund outcome unknown for {}", order.getOrderNo(), e);
            throw ApiException.serviceUnavailable("Could not reach PayPal; it is safe to try the refund again");
        }
    }

    private Map<String, Object> detailMap(Order order) {
        List<OrderItemResponse> items = orderItemRepository.findByOrderId(order.getId())
                .stream().map(OrderItemResponse::from).toList();
        Map<String, Object> result = new HashMap<>();
        result.put("order", OrderResponse.from(order));
        result.put("items", items);
        return result;
    }

    private static <E extends Enum<E>> E parseEnum(String value, Class<E> type) {
        if (value == null || value.isBlank()) return null;
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
