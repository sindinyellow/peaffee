package com.peaffee.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.peaffee.config.PaypalProperties;
import com.peaffee.entity.Order;
import com.peaffee.exception.ApiException;
import com.peaffee.repository.OrderRepository;
import com.peaffee.service.PaymentService;
import com.peaffee.service.PaypalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpServletRequest;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PaymentControllerWebhookTest {

    private final PaypalService paypalService = mock(PaypalService.class);
    private final PaymentService paymentService = mock(PaymentService.class);
    private final OrderRepository orders = mock(OrderRepository.class);
    private final PaymentController controller = new PaymentController(paypalService, paymentService, orders,
            new PaypalProperties("sandbox", "id", "secret", "HOOK"), new ObjectMapper());

    private static final String FULL_AMOUNT = "\"amount\":{\"currency_code\":\"USD\",\"value\":\"19.99\"}";

    @BeforeEach
    void order() {
        Order order = new Order();
        order.setOrderNo("PF-1");
        order.setPaypalOrderId("PP-1");
        order.setTotalCents(1999);
        when(orders.findByOrderNo("PF-1")).thenReturn(Optional.of(order));
    }

    @Test
    void verifiedCaptureFinalizesOrder() throws Exception {
        when(paypalService.verifyWebhook(any(), anyString())).thenReturn(true);
        assertThat(send()).isEqualTo(200);
        verify(paymentService).finalizeOrderPayment("PF-1", "PP-1", "CAP-1");
    }

    @Test
    void invalidSignatureIsRejected() throws Exception {
        when(paypalService.verifyWebhook(any(), anyString())).thenReturn(false);
        assertThat(send()).isEqualTo(400);
        verifyNoInteractions(paymentService);
    }

    @Test
    void verificationErrorAsksPaypalToRetry() throws Exception {
        when(paypalService.verifyWebhook(any(), anyString())).thenThrow(new IllegalStateException("down"));
        assertThat(send()).isEqualTo(503);
        verifyNoInteractions(paymentService);
    }

    @Test
    void temporaryFailureAsksPaypalToRetry() throws Exception {
        when(paypalService.verifyWebhook(any(), anyString())).thenReturn(true);
        when(paymentService.finalizeOrderPayment(any(), any(), any())).thenThrow(new IllegalStateException("db down"));
        assertThat(send()).isEqualTo(503);
    }

    @Test
    void permanentFailureIsNotRetried() throws Exception {
        when(paypalService.verifyWebhook(any(), anyString())).thenReturn(true);
        when(paymentService.finalizeOrderPayment(any(), any(), any())).thenThrow(ApiException.conflict("Insufficient stock"));
        assertThat(send()).isEqualTo(200);
    }

    /** Events PayPal really signed, for payments that are not the one we asked for. */
    @ParameterizedTest
    @ValueSource(strings = {
            "\"amount\":{\"currency_code\":\"USD\",\"value\":\"0.01\"}",
            "\"amount\":{\"currency_code\":\"JPY\",\"value\":\"19.99\"}",
            "\"amount\":{\"currency_code\":\"USD\",\"value\":\"abc\"}",
            "\"amount\":{}",
            "\"status\":\"COMPLETED\"",
            FULL_AMOUNT + ",\"supplementary_data\":{\"related_ids\":{\"order_id\":\"PP-OTHER\"}}"})
    void otherPaymentsDoNotConfirmTheOrder(String fields) throws Exception {
        when(paypalService.verifyWebhook(any(), anyString())).thenReturn(true);
        assertThat(send(fields)).isEqualTo(200);
        verifyNoInteractions(paymentService);
    }

    @Test
    void unknownOrderIsNotRetried() throws Exception {
        when(paypalService.verifyWebhook(any(), anyString())).thenReturn(true);
        when(orders.findByOrderNo("PF-1")).thenReturn(Optional.empty());
        assertThat(send()).isEqualTo(200);
        verifyNoInteractions(paymentService);
    }

    @Test
    void paymentWithoutRelatedOrderIdRequiresLookup() throws Exception {
        when(paypalService.verifyWebhook(any(), anyString())).thenReturn(true);
        when(paypalService.getOrder("PP-1")).thenReturn(Map.of("status", "COMPLETED", "id", "PP-1"));
        assertThat(send(FULL_AMOUNT)).isEqualTo(503);
        verifyNoInteractions(paymentService);
    }

    @Test
    void paymentWithoutRelatedOrderIdIsConfirmedFromItsBoundOrder() throws Exception {
        when(paypalService.verifyWebhook(any(), anyString())).thenReturn(true);
        var capture = Map.of("id", "CAP-1", "status", "COMPLETED",
                "amount", Map.of("currency_code", "USD", "value", "19.99"));
        when(paypalService.getOrder("PP-1")).thenReturn(Map.of("id", "PP-1", "status", "COMPLETED",
                "purchase_units", List.of(Map.of("payments", Map.of("captures", List.of(capture))))));
        var paid = new Order();
        paid.setPaymentStatus(Order.PaymentStatus.paid);
        when(paymentService.finalizeOrderPayment("PF-1", "PP-1", "CAP-1")).thenReturn(paid);
        assertThat(send(FULL_AMOUNT)).isEqualTo(200);
        verify(paymentService).finalizeOrderPayment("PF-1", "PP-1", "CAP-1");
    }

    @Test
    void signedEventCanBeMatchedByPaypalOrderWhenCustomIdIsMissing() throws Exception {
        when(paypalService.verifyWebhook(any(), anyString())).thenReturn(true);
        var existing = orders.findByOrderNo("PF-1");
        when(orders.findByPaypalOrderId("PP-1")).thenReturn(existing);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContent(("""
                {"event_type":"PAYMENT.CAPTURE.COMPLETED","resource":{"id":"CAP-1","status":"COMPLETED",
                "amount":{"currency_code":"USD","value":"19.99"},"supplementary_data":{"related_ids":{"order_id":"PP-1"}}}}
                """).getBytes(StandardCharsets.UTF_8));
        assertThat(controller.webhook(request).getStatusCode().value()).isEqualTo(200);
        verify(paymentService).finalizeOrderPayment("PF-1", "PP-1", "CAP-1");
    }

    @Test
    void denialOnAnOlderAttemptCannotReleaseCurrentStock() throws Exception {
        when(paypalService.verifyWebhook(any(), anyString())).thenReturn(true);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContent("""
                {"event_type":"PAYMENT.CAPTURE.DENIED","resource":{"id":"CAP-0","custom_id":"PF-1",
                "supplementary_data":{"related_ids":{"order_id":"PP-OLD"}}}}
                """.getBytes(StandardCharsets.UTF_8));
        assertThat(controller.webhook(request).getStatusCode().value()).isEqualTo(200);
        verifyNoInteractions(paymentService);
    }

    private int send() throws Exception {
        return send(FULL_AMOUNT + ",\"supplementary_data\":{\"related_ids\":{\"order_id\":\"PP-1\"}}");
    }

    private int send(String fields) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContent(("{\"event_type\":\"PAYMENT.CAPTURE.COMPLETED\","
                + "\"resource\":{\"id\":\"CAP-1\",\"custom_id\":\"PF-1\"," + fields + "}}").getBytes(StandardCharsets.UTF_8));
        return controller.webhook(request).getStatusCode().value();
    }
}
