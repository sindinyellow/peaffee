package com.peaffee.service;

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

    public PaymentService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                          ProductRepository productRepository, EmailService emailService) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.emailService = emailService;
    }

    /** Don't let a late create-order response overwrite a payment that is being confirmed. */
    @Transactional
    public void bindPaypalOrder(String orderNo, String previousId, String paypalOrderId) {
        Order order = lockedOrder(orderNo);
        if (order.getPaymentStatus() != Order.PaymentStatus.pending || order.isStockReserved()
                || !Objects.equals(previousId, order.getPaypalOrderId())) {
            throw ApiException.conflict("Payment has already started");
        }
        order.setPaypalOrderId(paypalOrderId);
    }

    /** Only the caller that creates the reservation may send the capture request. */
    @Transactional
    public boolean reserveStock(String orderNo, String paypalOrderId) {
        Order order = lockedOrder(orderNo);
        requirePaypalOrder(order, paypalOrderId);
        if (order.getPaymentStatus() == Order.PaymentStatus.paid) {
            return false;
        }
        if (order.getPaymentStatus() != Order.PaymentStatus.pending) {
            throw ApiException.badRequest("Order is not payable");
        }
        if (order.isStockReserved()) {
            return false;
        }
        deductStock(orderItemRepository.findByOrderId(order.getId()));
        orderRepository.setStockReserved(order.getId(), true);
        return true;
    }

    private Order lockedOrder(String orderNo) {
        return orderRepository.findByOrderNoForUpdate(orderNo)
                .orElseThrow(() -> ApiException.notFound("Order not found"));
    }

    private static void requirePaypalOrder(Order order, String paypalOrderId) {
        if (paypalOrderId == null || !paypalOrderId.equals(order.getPaypalOrderId())) {
            throw ApiException.conflict("PayPal order id does not match");
        }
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
        releaseStock(orderNo, null);
    }

    @Transactional
    public void releaseStock(String orderNo, String paypalOrderId) {
        Order order = lockedOrder(orderNo);
        if (paypalOrderId != null) requirePaypalOrder(order, paypalOrderId);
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
     * The single payment-confirm path (PayPal capture, PayPal webhook):
     * locks the order + product rows, deducts stock unless already reserved, marks paid/confirmed, emails after commit.
     * Idempotent: an already-paid order returns early.
     */
    @Transactional
    public Order finalizeOrderPayment(String orderNo, String paypalOrderId, String paypalCaptureId) {
        Order order = lockedOrder(orderNo);
        if (paypalOrderId != null) requirePaypalOrder(order, paypalOrderId);
        // A late or redelivered webhook must not turn a refunded order back into a paid one.
        if (order.getPaymentStatus() == Order.PaymentStatus.paid
                || order.getPaymentStatus() == Order.PaymentStatus.refunded) {
            return order;
        }
        if (order.getPaymentStatus() != Order.PaymentStatus.pending) {
            throw ApiException.conflict("Order is no longer payable");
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
}
