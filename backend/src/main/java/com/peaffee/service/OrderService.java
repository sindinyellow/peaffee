package com.peaffee.service;

import com.peaffee.config.AppProperties;
import com.peaffee.dto.order.CreateOrderRequest;
import com.peaffee.dto.order.OrderItemRequest;
import com.peaffee.entity.Order;
import com.peaffee.entity.OrderItem;
import com.peaffee.entity.Product;
import com.peaffee.exception.ApiException;
import com.peaffee.repository.OrderRepository;
import com.peaffee.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class OrderService {

    private static final String CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final EmailService emailService;
    private final PromoService promoService;
    private final AppProperties app;
    private final SecureRandom random = new SecureRandom();

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository,
                        EmailService emailService, PromoService promoService, AppProperties app) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.emailService = emailService;
        this.promoService = promoService;
        this.app = app;
    }

    /** Create an order + items in one transaction. Stock is validated here but only deducted when payment starts. */
    @Transactional
    public Order createOrder(CreateOrderRequest req, Long userId) {
        Order order = quote(req.items(), req.promoCode(), userId);
        var customer = req.customer();
        order.setCustomerEmail(customer.email().trim().toLowerCase(Locale.ROOT));
        if (order.isRequiresShipping()) {
            if (missing(customer.name()) || missing(customer.country()) || missing(customer.address())) {
                throw ApiException.badRequest("A recipient and shipping address are required");
            }
            order.setCustomerName(customer.name().strip());
            order.setCountry(customer.country().strip());
            order.setShippingAddress(customer.address().strip());
        }
        orderRepository.save(order);
        emailService.sendOrderConfirmationEmail(order, order.getItems());
        return order;
    }

    private static boolean missing(String value) {
        return value == null || value.isBlank();
    }

    /** Server-priced cart. Opening PayPal must not persist an order, email the buyer or reserve stock. */
    Order quote(List<OrderItemRequest> lines, String promoCode, Long userId) {
        int subtotal = 0;
        boolean requiresShipping = false;
        Set<String> seen = new HashSet<>();
        List<OrderItem> items = new ArrayList<>();
        for (OrderItemRequest itemReq : lines) {
            if (!seen.add(itemReq.slug())) throw ApiException.badRequest("Duplicate cart item");
            Product product = productRepository.findBySlugAndStatus(itemReq.slug(), Product.ProductStatus.active)
                    .orElseThrow(() -> ApiException.badRequest("Unknown or unavailable product: " + itemReq.slug()));
            if (product.getStock() < itemReq.quantity()) {
                throw ApiException.conflict("Not enough stock for " + product.getTitleEn());
            }
            requiresShipping |= product.isRequiresShipping();
            if ((long) product.getPriceCents() * itemReq.quantity() > Integer.MAX_VALUE - subtotal) {
                throw ApiException.badRequest("Order total is too high");
            }
            int lineTotal = product.getPriceCents() * itemReq.quantity();
            subtotal += lineTotal;

            OrderItem item = new OrderItem();
            item.setSlug(product.getSlug());
            item.setTitleEn(product.getTitleEn());
            item.setTitleCn(product.getTitleCn());
            item.setUnitPriceCents(product.getPriceCents());
            item.setQuantity(itemReq.quantity());
            item.setLineTotalCents(lineTotal);
            item.setImageUrl(product.getImageUrl());
            item.setProductId(product.getId());
            items.add(item);
        }

        int discountCents = 0;
        String appliedPromo = null;
        if (promoCode != null && !promoCode.isBlank()) {
            discountCents = promoService.calculateDiscount(promoCode, subtotal);
            if (discountCents > 0) {
                appliedPromo = promoCode.trim().toUpperCase(Locale.ROOT);
            }
        }
        int discountedSubtotal = Math.max(0, subtotal - discountCents);
        int shippingCents = requiresShipping ? computeShipping(discountedSubtotal) : 0;
        if (shippingCents > Integer.MAX_VALUE - discountedSubtotal) throw ApiException.badRequest("Order total is too high");

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setRequiresShipping(requiresShipping);
        order.setPaymentMethod(Order.PaymentMethod.paypal);
        order.setPaymentStatus(Order.PaymentStatus.pending);
        order.setItemsSubtotalCents(subtotal);
        order.setDiscountCents(discountCents);
        order.setPromoCode(appliedPromo);
        order.setShippingCents(shippingCents);
        order.setTotalCents(discountedSubtotal + shippingCents);
        for (OrderItem item : items) {
            item.setOrder(order);
            order.getItems().add(item);
        }
        return order;
    }

    public Order lookup(String email, String orderNo) {
        return orderRepository.findByCustomerEmailAndOrderNo(email.trim().toLowerCase(), orderNo.trim().toUpperCase())
                .orElseThrow(() -> ApiException.notFound("Order not found"));
    }

    public List<Order> listByUser(Long userId) {
        return orderRepository.findByUserIdOrderByPlacedAtDesc(userId);
    }

    public Order getOwned(String orderNo, Long userId) {
        return orderRepository.findByOrderNoAndUserId(orderNo.trim().toUpperCase(), userId)
                .orElseThrow(() -> ApiException.notFound("Order not found"));
    }

    /** Configurable flat shipping, waived at/above the free-shipping threshold (0 = free). */
    private int computeShipping(int subtotalCents) {
        int flat = app.shipping() == null ? 0 : app.shipping().flatCents();
        int threshold = app.shipping() == null ? 0 : app.shipping().freeThresholdCents();
        if (threshold > 0 && subtotalCents >= threshold) {
            return 0;
        }
        return Math.max(0, flat);
    }

    /** Human-facing order number: PF-<base36 millis>-<4 random base36>. */
    String generateOrderNo() {
        String ts = Long.toString(System.currentTimeMillis(), 36).toUpperCase();
        StringBuilder rand = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            rand.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        return "PF-" + ts + "-" + rand;
    }
}
