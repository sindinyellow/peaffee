package com.peaffee.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.peaffee.config.PaypalProperties;
import com.peaffee.dto.payment.CaptureRequest;
import com.peaffee.entity.Order;
import com.peaffee.exception.ApiException;
import com.peaffee.repository.OrderRepository;
import com.peaffee.service.PaymentService;
import com.peaffee.service.PaypalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PaymentControllerCaptureTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final PaypalService paypalService = mock(PaypalService.class);
    private final PaymentService paymentService = mock(PaymentService.class);
    private final OrderRepository orders = mock(OrderRepository.class);
    private final PaymentController controller = new PaymentController(paypalService, paymentService, orders,
            new PaypalProperties("sandbox", "id", "secret", "HOOK"), mapper);

    @BeforeEach
    void order() {
        Order order = new Order();
        order.setOrderNo("PF-1");
        order.setPaypalOrderId("PP-1");
        order.setTotalCents(1999);
        when(orders.findByOrderNo("PF-1")).thenReturn(Optional.of(order));
    }

    @Test
    void completedCaptureFinalizesOrder() throws Exception {
        paypalReturns("COMPLETED", "{\"captures\":[{\"id\":\"CAP-1\",\"status\":\"COMPLETED\","
                + "\"amount\":{\"currency_code\":\"USD\",\"value\":\"19.99\"}}]}");
        Order paid = new Order();
        paid.setPaymentStatus(Order.PaymentStatus.paid);
        paid.setOrderStatus(Order.OrderStatus.confirmed);
        when(paymentService.finalizeOrderPayment("PF-1", "PP-1", "CAP-1")).thenReturn(paid);

        assertThat(capture()).containsEntry("ok", true).containsEntry("payment_status", "paid");
    }

    @Test
    void pendingCaptureIsNotMarkedPaid() throws Exception {
        paypalReturns("COMPLETED", "{\"captures\":[{\"id\":\"CAP-1\",\"status\":\"PENDING\","
                + "\"amount\":{\"currency_code\":\"USD\",\"value\":\"19.99\"}}]}");
        assertRejected("PENDING");
    }

    @Test
    void wrongAmountIsRejected() throws Exception {
        paypalReturns("COMPLETED", "{\"captures\":[{\"id\":\"CAP-1\",\"status\":\"COMPLETED\","
                + "\"amount\":{\"currency_code\":\"USD\",\"value\":\"1.00\"}}]}");
        assertRejected("amount does not match");
    }

    @Test
    void wrongCurrencyIsRejected() throws Exception {
        paypalReturns("COMPLETED", "{\"captures\":[{\"id\":\"CAP-1\",\"status\":\"COMPLETED\","
                + "\"amount\":{\"currency_code\":\"JPY\",\"value\":\"19.99\"}}]}");
        assertRejected("amount does not match");
    }

    @Test
    void missingCaptureIsRejected() throws Exception {
        paypalReturns("COMPLETED", "{\"captures\":[]}");
        assertRejected("not completed");
    }

    private void assertRejected(String message) {
        assertThatThrownBy(this::capture).isInstanceOf(ApiException.class).hasMessageContaining(message);
        verify(paymentService, never()).finalizeOrderPayment(any(), any(), any());
    }

    private Map<String, Object> capture() {
        return controller.capture(new CaptureRequest("PF-1", "PP-1"));
    }

    /** Response shape of PayPal POST /v2/checkout/orders/{id}/capture. */
    @SuppressWarnings("unchecked")
    private void paypalReturns(String status, String payments) throws Exception {
        when(paypalService.capture("PP-1")).thenReturn(mapper.readValue("{\"id\":\"PP-1\",\"status\":\"" + status
                + "\",\"purchase_units\":[{\"reference_id\":\"PF-1\",\"payments\":" + payments + "}]}", Map.class));
    }
}
