package com.peaffee.controller;

import com.peaffee.controller.admin.AdminOrderController;
import com.peaffee.entity.Order;
import com.peaffee.exception.ApiException;
import com.peaffee.repository.OrderRepository;
import com.peaffee.service.PaymentService;
import com.peaffee.service.PaypalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AdminRefundTest {

    private final PaypalService paypal = mock(PaypalService.class);
    private final PaymentService payments = mock(PaymentService.class);
    private final OrderRepository orders = mock(OrderRepository.class);
    private final AdminOrderController admin = new AdminOrderController(orders, null, payments, null, paypal);
    private final Order order = new Order();

    @BeforeEach
    void paidOrder() {
        order.setOrderNo("PF-1");
        order.setPaymentMethod(Order.PaymentMethod.paypal);
        order.setPaymentStatus(Order.PaymentStatus.paid);
        order.setPaypalCaptureId("CAP-1");
        when(orders.findByOrderNo("PF-1")).thenReturn(Optional.of(order));
        when(payments.markRefunded("PF-1")).thenReturn(order);
    }

    @Test
    void refundsThroughPaypal() {
        when(paypal.refund("CAP-1")).thenReturn(Map.of("status", "COMPLETED"));
        admin.refund("PF-1");
        verify(payments).markRefunded("PF-1");
    }

    @Test
    void pendingRefundIsAccepted() {
        when(paypal.refund("CAP-1")).thenReturn(Map.of("status", "PENDING"));
        admin.refund("PF-1");
        verify(payments).markRefunded("PF-1");
    }

    @Test
    void alreadyRefundedAtPaypalOnlyUpdatesOrder() {
        when(paypal.refund("CAP-1")).thenThrow(clientError("CAPTURE_FULLY_REFUNDED"));
        admin.refund("PF-1");
        verify(payments).markRefunded("PF-1");
    }

    @Test
    void failuresLeaveOrderPaid() {
        when(paypal.refund("CAP-1")).thenReturn(Map.of("status", "FAILED"))
                .thenThrow(clientError("REFUND_TIME_LIMIT_EXCEEDED"))
                .thenThrow(new ResourceAccessException("timeout"));
        for (int i = 0; i < 3; i++) {
            assertThatThrownBy(() -> admin.refund("PF-1")).isInstanceOf(ApiException.class);
        }
        verify(payments, never()).markRefunded(any());
    }

    @Test
    void missingCaptureIdIsRejected() {
        order.setPaypalCaptureId(null);
        assertThatThrownBy(() -> admin.refund("PF-1")).isInstanceOf(ApiException.class);
        verifyNoInteractions(paypal);
        verify(payments, never()).markRefunded(any());
    }

    @Test
    void westernUnionIsOnlyMarked() {
        order.setPaymentMethod(Order.PaymentMethod.western_union);
        admin.refund("PF-1");
        verifyNoInteractions(paypal);
        verify(payments).markRefunded("PF-1");
    }

    private static HttpClientErrorException clientError(String issue) {
        return HttpClientErrorException.create(HttpStatus.UNPROCESSABLE_ENTITY, "", null,
                ("{\"details\":[{\"issue\":\"" + issue + "\"}]}").getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8);
    }
}
