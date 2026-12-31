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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PaymentControllerCaptureTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final PaypalService paypalService = mock(PaypalService.class);
    private final PaymentService paymentService = mock(PaymentService.class);
    private final OrderRepository orders = mock(OrderRepository.class);
    private final PaymentController controller = new PaymentController(paypalService, paymentService, orders,
            new PaypalProperties("sandbox", "id", "secret", "HOOK"), mapper);
    private final Order order = new Order();
    private static final CaptureRequest REQUEST = new CaptureRequest("PF-1", "PP-1");

    @BeforeEach
    void order() {
        order.setOrderNo("PF-1");
        order.setPaypalOrderId("PP-1");
        order.setTotalCents(1999);
        when(orders.findByOrderNo("PF-1")).thenReturn(Optional.of(order));
        when(paymentService.reserveStock("PF-1", "PP-1")).thenAnswer(invocation -> {
            if (order.isStockReserved()) return false;
            order.setStockReserved(true);
            return true;
        });
    }

    @Test
    void completedCaptureFinalizesOrder() throws Exception {
        paypalReturns("COMPLETED", "{\"captures\":[{\"id\":\"CAP-1\",\"status\":\"COMPLETED\","
                + "\"amount\":{\"currency_code\":\"USD\",\"value\":\"19.99\"}}]}");
        expectPayment();

        assertThat(capture()).containsEntry("ok", true).containsEntry("payment_status", "paid");
        verify(paypalService, never()).getOrder(any());
    }

    @Test
    void pendingCaptureIsNotMarkedPaid() throws Exception {
        paypalReturns("COMPLETED", "{\"captures\":[{\"id\":\"CAP-1\",\"status\":\"PENDING\","
                + "\"amount\":{\"currency_code\":\"USD\",\"value\":\"19.99\"}}]}");
        assertRejected("being confirmed");
        verify(paypalService).getOrder("PP-1");
        verify(paymentService, never()).releaseStock(any(), any());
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
        assertRejected("being confirmed");
    }

    @Test
    void minimalCompletedResponseIsConfirmedByLookup() {
        when(paypalService.capture("PP-1")).thenReturn(Map.of("id", "PP-1", "status", "COMPLETED", "links", List.of()));
        when(paypalService.getOrder("PP-1")).thenReturn(details("PP-1", "PF-1", "COMPLETED", "19.99", "USD"));
        expectPayment();
        assertThat(capture()).containsEntry("payment_status", "paid");
        verify(paypalService).capture("PP-1");
        verify(paypalService).getOrder("PP-1");
    }

    @Test
    void alreadyCapturedIsRecoveredWithoutChargingAgain() {
        when(paypalService.capture("PP-1")).thenThrow(HttpClientErrorException.create(HttpStatus.UNPROCESSABLE_ENTITY,
                "", null, "ORDER_ALREADY_CAPTURED".getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8));
        when(paypalService.getOrder("PP-1")).thenReturn(details("PP-1", "PF-1", "COMPLETED", "19.99", "USD"));
        expectPayment();
        assertThat(capture()).containsEntry("ok", true);
        verify(paypalService).capture("PP-1");
        verify(paymentService, never()).releaseStock(any(), any());
    }

    @Test
    void timeoutAndUnavailableLookupCanBeConfirmedLaterWithoutRecapturing() {
        when(paypalService.capture("PP-1")).thenThrow(new ResourceAccessException("timeout"));
        when(paypalService.getOrder("PP-1")).thenThrow(new HttpServerErrorException(HttpStatus.BAD_GATEWAY))
                .thenReturn(details("PP-1", "PF-1", "PENDING", "19.99", "USD"))
                .thenReturn(details("PP-1", "PF-1", "COMPLETED", "19.99", "USD"));
        expectPayment();
        assertRejected("being confirmed");
        assertThat(controller.status(REQUEST)).containsEntry("ok", false).containsEntry("can_retry", false);
        assertThat(capture()).containsEntry("ok", true);
        verify(paypalService).capture("PP-1");
        verify(paymentService, never()).releaseStock(any(), any());
    }

    @Test
    void cannotQueryAnUnrelatedPaymentOrStartOneUsingStatus() {
        assertThatThrownBy(() -> controller.status(new CaptureRequest("PF-1", "OTHER")))
                .isInstanceOf(ApiException.class);
        assertThat(controller.status(REQUEST)).containsEntry("ok", false).containsEntry("can_retry", true);
        verifyNoInteractions(paypalService, paymentService);
    }

    @Test
    void paidOrdersAreIdempotentAndRefundedOnesAreNotPaid() {
        order.setPaymentStatus(Order.PaymentStatus.paid);
        assertThat(capture()).containsEntry("ok", true);
        assertThat(controller.status(REQUEST)).containsEntry("ok", true);
        order.setPaymentStatus(Order.PaymentStatus.refunded);
        assertThat(controller.status(REQUEST)).containsEntry("ok", false);
        verifyNoInteractions(paypalService, paymentService);
    }

    @Test
    void lookupRejectsUnrelatedOrUnderpaidCaptures() {
        order.setStockReserved(true);
        for (var data : List.of(details("OTHER", "PF-1", "COMPLETED", "19.99", "USD"),
                details("PP-1", "OTHER", "COMPLETED", "19.99", "USD"),
                details("PP-1", "PF-1", "COMPLETED", "1.00", "USD"),
                details("PP-1", "PF-1", "COMPLETED", "19.99", "JPY"))) {
            when(paypalService.getOrder("PP-1")).thenReturn(data);
            assertThatThrownBy(() -> controller.status(REQUEST)).isInstanceOf(ApiException.class);
        }
        verifyNoInteractions(paymentService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"DECLINED", "DENIED", "FAILED"})
    void onlyDefinitiveFailureReleasesStock(String status) {
        when(paypalService.capture("PP-1")).thenThrow(new HttpServerErrorException(HttpStatus.SERVICE_UNAVAILABLE));
        when(paypalService.getOrder("PP-1")).thenReturn(details("PP-1", "PF-1", status, "19.99", "USD"));
        assertRejected("declined");
        verify(paymentService).releaseStock("PF-1", "PP-1");
    }

    private void expectPayment() {
        Order paid = new Order();
        paid.setOrderNo("PF-1");
        paid.setPaymentStatus(Order.PaymentStatus.paid);
        paid.setOrderStatus(Order.OrderStatus.confirmed);
        when(paymentService.finalizeOrderPayment("PF-1", "PP-1", "CAP-1")).thenReturn(paid);
    }

    private static Map<String, Object> details(String id, String ref, String status, String value, String currency) {
        var capture = Map.of("id", "CAP-1", "status", status, "amount", Map.of("currency_code", currency, "value", value));
        return Map.of("id", id, "status", "COMPLETED", "purchase_units",
                List.of(Map.of("custom_id", ref, "payments", Map.of("captures", List.of(capture)))));
    }

    private void assertRejected(String message) {
        assertThatThrownBy(this::capture).isInstanceOf(ApiException.class).hasMessageContaining(message);
        verify(paymentService, never()).finalizeOrderPayment(any(), any(), any());
    }

    private Map<String, Object> capture() {
        return controller.capture(REQUEST);
    }

    /** Response shape of PayPal POST /v2/checkout/orders/{id}/capture. */
    @SuppressWarnings("unchecked")
    private void paypalReturns(String status, String payments) throws Exception {
        when(paypalService.capture("PP-1")).thenReturn(mapper.readValue("{\"id\":\"PP-1\",\"status\":\"" + status
                + "\",\"purchase_units\":[{\"reference_id\":\"PF-1\",\"payments\":" + payments + "}]}", Map.class));
    }
}
