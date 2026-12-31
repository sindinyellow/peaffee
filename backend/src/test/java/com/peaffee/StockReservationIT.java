package com.peaffee;

import com.peaffee.controller.PaymentController;
import com.peaffee.controller.admin.AdminOrderController;
import com.peaffee.dto.payment.CaptureRequest;
import com.peaffee.entity.Order;
import com.peaffee.entity.OrderItem;
import com.peaffee.entity.Product;
import com.peaffee.exception.ApiException;
import com.peaffee.repository.OrderRepository;
import com.peaffee.repository.ProductRepository;
import com.peaffee.service.PaymentService;
import com.peaffee.service.PaypalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Needs a throwaway PostgreSQL database: TEST_DATABASE_URL=postgres://user:pass@host:port/db */
@EnabledIfEnvironmentVariable(named = "TEST_DATABASE_URL", matches = ".+")
@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK, properties = {
        "DATABASE_URL=${TEST_DATABASE_URL}",
        "JWT_SECRET=test-only-secret-test-only-secret-0123456789",
        "SMTP_HOST=", "ADMIN_EMAIL=", "PAYPAL_CLIENT_ID="})
class StockReservationIT {

    @MockitoBean PaypalService paypal;
    @Autowired MockMvc mvc;
    @Autowired PaymentController controller;
    @Autowired AdminOrderController admin;
    @Autowired PaymentService payments;
    @Autowired OrderRepository orders;
    @Autowired ProductRepository products;

    private Product product;

    @BeforeEach
    void lastItem() {
        product = products.findAll().get(0);
        product.setStock(1);
        products.save(product);
    }

    @Test
    void guestCheckoutCanOnlyConfirmItsOwnPaymentOverHttp() throws Exception {
        Order o = order();
        String id = o.getPaypalOrderId();
        String body = """
                {"order_no":"%s","paypal_order_id":"%s"}
                """.formatted(o.getOrderNo(), id);
        when(paypal.capture(id)).thenReturn(Map.of("id", id, "status", "COMPLETED"));
        when(paypal.getOrder(id)).thenReturn(result(id, "PENDING")).thenReturn(result(id, "COMPLETED"));
        mvc.perform(post("/api/payments/paypal/capture").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isServiceUnavailable());
        mvc.perform(post("/api/payments/paypal/status").contentType(MediaType.APPLICATION_JSON)
                        .content(body.replace(id, "OTHER")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/payments/paypal/status").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.payment_status").value("paid"))
                .andExpect(jsonPath("$.order_no").value(o.getOrderNo()));
        verify(paypal).capture(id);
        assertThat(reload(o).getPaypalCaptureId()).isEqualTo("CAP-" + id);
        assertThat(stock()).isZero();
    }

    @Test
    void onlyOneBuyerIsChargedForTheLastItem() throws Exception {
        List<Order> buyers = List.of(order(), order(), order(), order(), order(), order());
        AtomicInteger charged = new AtomicInteger();
        when(paypal.capture(anyString())).thenAnswer(i -> {
            charged.incrementAndGet();
            Thread.sleep(200);
            return result(i.getArgument(0), "COMPLETED");
        });
        AtomicInteger soldOut = new AtomicInteger();
        CountDownLatch start = new CountDownLatch(1);
        try (var pool = new AutoPool(buyers.size())) {
            var futures = buyers.stream().map(o -> pool.executor.submit(() -> {
                start.await();
                try {
                    capture(o);
                } catch (ApiException e) {
                    assertThat(e.getStatus()).isEqualTo(409);
                    soldOut.incrementAndGet();
                }
                return null;
            })).toList();
            start.countDown();
            for (var f : futures) f.get();
        }
        assertThat(charged).hasValue(1);
        assertThat(soldOut).hasValue(5);
        assertThat(stock()).isZero();
        assertThat(buyers.stream().filter(o -> reload(o).getPaymentStatus() == Order.PaymentStatus.paid)).hasSize(1);
    }

    @Test
    void repeatedApprovalAndConcurrentWebhookCannotChargeOrDeductTwice() throws Exception {
        Order o = order();
        String id = o.getPaypalOrderId();
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch finish = new CountDownLatch(1);
        when(paypal.capture(id)).thenAnswer(i -> {
            started.countDown();
            assertThat(finish.await(10, TimeUnit.SECONDS)).isTrue();
            return result(id, "COMPLETED");
        });
        when(paypal.getOrder(id)).thenReturn(Map.of("id", id, "status", "APPROVED"));
        try (var pool = new AutoPool(1)) {
            var first = pool.executor.submit(() -> capture(o));
            assertThat(started.await(10, TimeUnit.SECONDS)).isTrue();
            assertThatThrownBy(() -> capture(o)).hasMessageContaining("being confirmed");
            assertThatThrownBy(() -> payments.bindPaypalOrder(o.getOrderNo(), id, "OTHER"))
                    .hasMessageContaining("already started");
            payments.finalizeOrderPayment(o.getOrderNo(), id, "CAP-" + id);
            finish.countDown();
            first.get(10, TimeUnit.SECONDS);
        }
        capture(o);
        verify(paypal).capture(id);
        verify(paypal).getOrder(id);
        assertThat(stock()).isZero();
        assertThat(reload(o).getPaymentStatus()).isEqualTo(Order.PaymentStatus.paid);
        assertThat(reload(o).isStockReserved()).isFalse();
    }

    @Test
    void interruptedPaymentRecoversByStatusWithoutRecharging() {
        Order o = order();
        String id = o.getPaypalOrderId();
        when(paypal.capture(id)).thenReturn(Map.of("id", id, "status", "COMPLETED"));
        when(paypal.getOrder(id)).thenThrow(new ResourceAccessException("timeout")).thenReturn(result(id, "COMPLETED"));
        assertThatThrownBy(() -> capture(o)).hasMessageContaining("being confirmed");
        assertThat(reload(o).isStockReserved()).isTrue();
        var req = new CaptureRequest(o.getOrderNo(), id);
        assertThat(controller.status(req)).containsEntry("payment_status", "paid");
        assertThat(controller.status(req)).containsEntry("ok", true);
        verify(paypal).capture(id);
        assertThat(reload(o).getPaypalCaptureId()).isEqualTo("CAP-" + id);
        assertThat(reload(o).isStockReserved()).isFalse();
        assertThat(stock()).isZero();
    }

    @Test
    void declinedPaymentReturnsStockAndCanBeRetried() {
        Order o = order();
        when(paypal.capture(o.getPaypalOrderId())).thenThrow(clientError("INSTRUMENT_DECLINED"))
                .thenReturn(result(o.getPaypalOrderId(), "COMPLETED"));
        assertThatThrownBy(() -> capture(o)).isInstanceOf(ApiException.class);
        assertThat(stock()).isEqualTo(1);
        capture(o);
        assertThat(stock()).isZero();
        assertThat(reload(o).getPaymentStatus()).isEqualTo(Order.PaymentStatus.paid);
        assertThat(reload(o).isStockReserved()).isFalse();
    }

    @Test
    void pendingPaymentKeepsStockUntilWebhookConfirms() {
        Order o = order();
        when(paypal.capture(o.getPaypalOrderId())).thenReturn(result(o.getPaypalOrderId(), "PENDING"));
        assertThatThrownBy(() -> capture(o)).isInstanceOf(ApiException.class);
        assertThat(stock()).isZero();
        payments.finalizeOrderPayment(o.getOrderNo(), null, "CAP-" + o.getPaypalOrderId());
        assertThat(stock()).isZero();
        assertThat(reload(o).getPaymentStatus()).isEqualTo(Order.PaymentStatus.paid);
        payments.releaseStock(o.getOrderNo());
        assertThat(stock()).isZero();
    }

    @Test
    void unknownOutcomeKeepsStockUntilAdminCancels() {
        Order o = order();
        when(paypal.capture(o.getPaypalOrderId())).thenThrow(new ResourceAccessException("timeout"));
        assertThatThrownBy(() -> capture(o)).isInstanceOf(ApiException.class).hasMessageContaining("being confirmed");
        assertThat(stock()).isZero();
        admin.patchStatus(o.getOrderNo(), new AdminOrderController.StatusRequest(Order.OrderStatus.cancelled));
        assertThat(stock()).isEqualTo(1);
        payments.releaseStock(o.getOrderNo());
        assertThat(stock()).isEqualTo(1);
    }

    @Test
    void alreadyCapturedKeepsStock() {
        Order o = order();
        when(paypal.capture(o.getPaypalOrderId())).thenThrow(clientError("ORDER_ALREADY_CAPTURED"));
        assertThatThrownBy(() -> capture(o)).isInstanceOf(ApiException.class);
        assertThat(stock()).isZero();
    }

    @Test
    void cancelledOrderIsNeverCharged() {
        Order o = order();
        admin.patchStatus(o.getOrderNo(), new AdminOrderController.StatusRequest(Order.OrderStatus.cancelled));
        assertThatThrownBy(() -> capture(o)).isInstanceOf(ApiException.class);
        verify(paypal, never()).capture(anyString());
        assertThat(stock()).isEqualTo(1);
    }

    @Test
    void redeliveredWebhookDoesNotReviveRefundedOrder() {
        Order o = order();
        String captureId = "CAP-" + o.getPaypalOrderId();
        payments.finalizeOrderPayment(o.getOrderNo(), null, captureId);
        when(paypal.refund(captureId)).thenReturn(Map.of("status", "COMPLETED"));
        admin.refund(o.getOrderNo());
        payments.finalizeOrderPayment(o.getOrderNo(), null, captureId);
        assertThat(reload(o).getPaymentStatus()).isEqualTo(Order.PaymentStatus.refunded);
        assertThat(stock()).isZero();
    }

    @Test
    void staleOrderSaveDoesNotLoseReservation() {
        Order stale = order();
        payments.reserveStock(stale.getOrderNo(), stale.getPaypalOrderId());
        orders.save(stale);
        assertThat(reload(stale).isStockReserved()).isTrue();
    }

    private void capture(Order o) {
        controller.capture(new CaptureRequest(o.getOrderNo(), o.getPaypalOrderId()));
    }

    private int stock() {
        return products.findById(product.getId()).orElseThrow().getStock();
    }

    private Order reload(Order o) {
        return orders.findById(o.getId()).orElseThrow();
    }

    private Order order() {
        String id = UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        Order o = new Order();
        o.setOrderNo("PF-" + id);
        o.setPaypalOrderId("PP-" + id);
        o.setCustomerName("T");
        o.setCustomerEmail("t@example.com");
        o.setCountry("US");
        o.setShippingAddress("A");
        o.setPaymentMethod(Order.PaymentMethod.paypal);
        o.setItemsSubtotalCents(1000);
        o.setTotalCents(1000);
        OrderItem item = new OrderItem();
        item.setOrder(o);
        item.setProductId(product.getId());
        item.setSlug(product.getSlug());
        item.setTitleEn("Item");
        item.setTitleCn("Item");
        item.setQuantity(1);
        item.setUnitPriceCents(1000);
        item.setLineTotalCents(1000);
        o.getItems().add(item);
        return orders.save(o);
    }

    private static Map<String, Object> result(String paypalId, String captureStatus) {
        return Map.of("id", paypalId, "status", "COMPLETED", "purchase_units", List.of(Map.of("payments", Map.of("captures",
                List.of(Map.of("id", "CAP-" + paypalId, "status", captureStatus,
                        "amount", Map.of("currency_code", "USD", "value", "10.00")))))));
    }

    private static HttpClientErrorException clientError(String issue) {
        return HttpClientErrorException.create(HttpStatus.UNPROCESSABLE_ENTITY, "", null,
                ("{\"details\":[{\"issue\":\"" + issue + "\"}]}").getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8);
    }

    private static final class AutoPool implements AutoCloseable {
        final java.util.concurrent.ExecutorService executor;
        AutoPool(int n) { executor = Executors.newFixedThreadPool(n); }
        @Override public void close() { executor.shutdownNow(); }
    }
}
