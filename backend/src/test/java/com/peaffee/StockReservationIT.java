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
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Needs a throwaway PostgreSQL database: TEST_DATABASE_URL=postgres://user:pass@host:port/db */
@EnabledIfEnvironmentVariable(named = "TEST_DATABASE_URL", matches = ".+")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK, properties = {
        "DATABASE_URL=${TEST_DATABASE_URL}",
        "JWT_SECRET=test-only-secret-test-only-secret-0123456789",
        "SMTP_HOST=", "ADMIN_EMAIL=", "PAYPAL_CLIENT_ID="})
class StockReservationIT {

    @MockitoBean PaypalService paypal;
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
        assertThatThrownBy(() -> capture(o)).isInstanceOf(ResourceAccessException.class);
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
        payments.reserveStock(stale.getOrderNo());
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
        return Map.of("status", "COMPLETED", "purchase_units", List.of(Map.of("payments", Map.of("captures",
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
