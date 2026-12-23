package com.peaffee.service;

import com.peaffee.config.WuProperties;
import com.peaffee.dto.order.WuInstructionsResponse;
import com.peaffee.entity.Order;
import com.peaffee.entity.OrderItem;
import com.peaffee.exception.ApiException;
import com.peaffee.repository.OrderItemRepository;
import com.peaffee.repository.OrderRepository;
import com.peaffee.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Service
public class PaymentService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final EmailService emailService;
    private final WuProperties wu;

    public PaymentService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                          ProductRepository productRepository, EmailService emailService, WuProperties wu) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.emailService = emailService;
        this.wu = wu;
    }

    /**
     * Deduct stock for an order right before charging the customer, so nobody pays for an item
     * that is gone. Idempotent; throws (and changes nothing) when any item is short.
     */
    @Transactional
    public void reserveStock(String orderNo) {
        Order order = orderRepository.findByOrderNoForUpdate(orderNo)
                .orElseThrow(() -> ApiException.notFound("Order not found"));
        if (order.getPaymentStatus() != Order.PaymentStatus.pending) {
            throw ApiException.badRequest("Order is not payable");
        }
        if (order.isStockReserved()) {
            return;
        }
        deductStock(orderItemRepository.findByOrderId(order.getId()));
        orderRepository.setStockReserved(order.getId(), true);
    }

    /** Record a refund that has already been issued. Idempotent; stock is not returned automatically. */
    @Transactional
    public Order markRefunded(String orderNo) {
        Order order = orderRepository.findByOrderNoForUpdate(orderNo)
                .orElseThrow(() -> ApiException.notFound("Order not found"));
        order.setPaymentStatus(Order.PaymentStatus.refunded);
        return orderRepository.save(order);
    }

    /** Give reserved stock back once it is certain the order was not paid. No-op otherwise. */
    @Transactional
    public void releaseStock(String orderNo) {
        Order order = orderRepository.findByOrderNoForUpdate(orderNo)
                .orElseThrow(() -> ApiException.notFound("Order not found"));
        if (!order.isStockReserved()) {
            return;
        }
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        lockProducts(items);
        for (OrderItem item : items) {
            if (item.getProductId() != null) {
                productRepository.incrementStock(item.getProductId(), item.getQuantity());
            }
        }
        orderRepository.setStockReserved(order.getId(), false);
    }

    private void deductStock(List<OrderItem> items) {
        lockProducts(items);
        for (OrderItem item : items) {
            if (item.getProductId() != null
                    && productRepository.decrementStockIfEnough(item.getProductId(), item.getQuantity()) == 0) {
                throw ApiException.conflict("Insufficient stock for " + item.getTitleEn());
            }
        }
    }

    private void lockProducts(List<OrderItem> items) {
        List<Long> productIds = items.stream().map(OrderItem::getProductId).filter(Objects::nonNull).toList();
        if (!productIds.isEmpty()) {
            productRepository.lockByIds(productIds);
        }
    }

    /**
     * The single payment-confirm path (PayPal capture, PayPal webhook, admin WU mark-paid):
     * locks the order + product rows, deducts stock unless already reserved, marks paid/confirmed, emails after commit.
     * Idempotent: an already-paid order returns early.
     */
    @Transactional
    public Order finalizeOrderPayment(String orderNo, String paypalOrderId, String paypalCaptureId) {
        Order order = orderRepository.findByOrderNoForUpdate(orderNo)
                .orElseThrow(() -> ApiException.notFound("Order not found"));
        // A late or redelivered webhook must not turn a refunded order back into a paid one.
        if (order.getPaymentStatus() == Order.PaymentStatus.paid
                || order.getPaymentStatus() == Order.PaymentStatus.refunded) {
            return order;
        }

        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        if (order.isStockReserved()) {
            orderRepository.setStockReserved(order.getId(), false); // already deducted by reserveStock
        } else {
            deductStock(items);
        }

        order.setPaymentStatus(Order.PaymentStatus.paid);
        order.setOrderStatus(Order.OrderStatus.confirmed);
        order.setPaidAt(Instant.now());
        if (paypalOrderId != null) order.setPaypalOrderId(paypalOrderId);
        if (paypalCaptureId != null) order.setPaypalCaptureId(paypalCaptureId);
        orderRepository.save(order);

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                emailService.sendPaymentReceivedEmail(order, items);
            }
        });
        return order;
    }

    public WuInstructionsResponse wuInstructions(int totalCents) {
        return new WuInstructionsResponse(
                wu.beneficiary() == null || wu.beneficiary().isBlank() ? "Peaffee" : wu.beneficiary(),
                wu.bank(), wu.account(), wu.swift(), wu.currency(),
                String.format("%.2f", totalCents / 100.0));
    }
}
