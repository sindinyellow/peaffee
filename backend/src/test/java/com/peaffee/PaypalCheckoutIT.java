package com.peaffee;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.peaffee.controller.admin.AdminOrderController;
import com.peaffee.dto.order.OrderItemRequest;
import com.peaffee.dto.payment.ShippingAddress;
import com.peaffee.entity.Order;
import com.peaffee.entity.Product;
import com.peaffee.entity.User;
import com.peaffee.exception.ApiException;
import com.peaffee.repository.OrderRepository;
import com.peaffee.repository.ProductRepository;
import com.peaffee.repository.UserRepository;
import com.peaffee.security.JwtUtil;
import com.peaffee.service.EmailService;
import com.peaffee.service.PaypalCheckoutService;
import com.peaffee.service.PaypalCheckoutService.Approval;
import com.peaffee.service.PaypalCheckoutService.Confirm;
import com.peaffee.service.PaypalCheckoutService.Prepared;
import com.peaffee.service.PaypalCheckoutService.Start;
import com.peaffee.service.PaypalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.client.ResourceAccessException;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Only run on a throwaway database. The PayPal client and outbound email are always mocked. */
@EnabledIfEnvironmentVariable(named = "TEST_DATABASE_URL", matches = ".+")
@AutoConfigureMockMvc
@SpringBootTest(properties = {"DATABASE_URL=${TEST_DATABASE_URL}", "JWT_SECRET=test-only-secret-test-only-secret-0123456789",
        "SMTP_HOST=", "ADMIN_EMAIL=", "PAYPAL_CLIENT_ID=test-only", "SHIPPING_FLAT_CENTS=500",
        "SHIPPING_FREE_THRESHOLD_CENTS=0"})
class PaypalCheckoutIT {
    @MockitoBean PaypalService paypal;
    @MockitoBean EmailService mail;
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired PaypalCheckoutService checkout;
    @Autowired OrderRepository orders;
    @Autowired UserRepository users;
    @Autowired JwtUtil jwt;
    @Autowired ProductRepository products;
    @Autowired AdminOrderController admin;
    @Autowired JdbcTemplate jdbc;
    @Autowired SpringTemplateEngine templates;

    private final String pp = "PP-" + UUID.randomUUID();
    private final ShippingAddress destination = new ShippingAddress("Receiver", "10 Green Way", "Unit 5",
            "Seattle", "WA", "98101", "US");
    private Product physical;
    private Product digital;
    private String orderNo;

    @BeforeEach
    void seed() {
        physical = product(true, 1000);
        digital = product(false, 100);
        when(paypal.createOrder(any(Order.class), any(), eq(true))).thenAnswer(call -> {
            orderNo = call.getArgument(0, Order.class).getOrderNo();
            return Map.of("id", pp);
        });
    }

    @Test
    void guestCanSkipAllFieldsAndCancelWithoutCreatingAnOrder() throws Exception {
        mvc.perform(get("/api/config")).andExpect(jsonPath("$.paypalClientId").value("test-only"))
                .andExpect(jsonPath("$.shipping.flat_cents").value(500));
        mvc.perform(get("/api/products/" + digital.getSlug())).andExpect(jsonPath("$.product.requires_shipping").value(false));
        long before = orders.count();
        Approval approval = start(digital);
        assertThat(orders.count()).isEqualTo(before);
        assertThat(approval.paypalOrderId()).isEqualTo(pp);
        assertThat(products.findById(digital.getId()).orElseThrow().getStock()).isOne();
        verifyNoInteractions(mail);
        verify(paypal, never()).capture(anyString());
    }

    @Test
    void digitalCheckoutIgnoresAddressesAndSendsOneReceipt() throws Exception {
        Approval approval = start(digital);
        var unit = unit("1.00");
        unit.put("shipping", destination.toPaypal());
        when(paypal.getOrder(pp)).thenReturn(approved(unit));
        mvc.perform(request("review", approval)).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("payer@example.com"))
                .andExpect(jsonPath("$.requires_shipping").value(false))
                .andExpect(jsonPath("$.shipping").doesNotExist());
        var confirm = new Confirm(approval, "Notice@Example.com", null);
        mvc.perform(request("prepare", confirm)).andExpect(status().isOk()).andExpect(jsonPath("$.order_no").value(orderNo));
        Order order = reload();
        assertThat(order.isRequiresShipping()).isFalse();
        assertThat(order.getCustomerEmail()).isEqualTo("notice@example.com");
        assertThat(order.getShippingCents()).isZero();
        assertThat(order.getShippingAddress()).isNull();
        assertThat(order.getCustomerName()).isNull();
        verifyNoInteractions(mail);
        verify(paypal, never()).capture(anyString());
        mvc.perform(request("create-order", Map.of("order_id", order.getId()))).andExpect(status().isBadRequest());
        var capture = Map.of("id", "CAP-" + pp, "status", "COMPLETED", "amount", unit.get("amount"));
        unit.put("payments", Map.of("captures", List.of(capture)));
        when(paypal.capture(pp)).thenReturn(Map.of("id", pp, "status", "COMPLETED", "purchase_units", List.of(unit)));
        var body = Map.of("order_no", orderNo, "paypal_order_id", pp);
        for (int i = 0; i < 2; i++) {
            mvc.perform(request("capture", body)).andExpect(status().isOk()).andExpect(jsonPath("$.ok").value(true))
                    .andExpect(jsonPath("$.requires_shipping").value(false));
        }
        verify(paypal).capture(pp);
        verify(mail).sendPaymentReceivedEmail(any(), any());
        assertThat(reload().getOrderStatus()).isEqualTo(Order.OrderStatus.confirmed);
        assertThat(products.findById(digital.getId()).orElseThrow().getStock()).isZero();
        assertThatThrownBy(() -> admin.patchStatus(orderNo, new AdminOrderController.StatusRequest(Order.OrderStatus.shipped)))
                .isInstanceOf(ApiException.class);
        admin.patchStatus(orderNo, new AdminOrderController.StatusRequest(Order.OrderStatus.completed));
        assertThat(reload().getOrderStatus()).isEqualTo(Order.OrderStatus.completed);
        Context context = new Context();
        context.setVariable("order", reload());
        context.setVariable("items", List.of());
        assertThat(templates.process("email/payment-received", context)).contains("No shipment").doesNotContain("Hi null", "preparing");
        assertThat(templates.process("email/order-confirmation", context)).contains("No shipment").doesNotContain("Shipping to");
    }

    @Test
    void mixedCartCannotBypassShippingAndHonorsCoupon() throws Exception {
        var items = List.of(line(digital), line(physical));
        var start = Map.of("items", items, "requires_shipping", false, "promo_code", "WELCOME10", "expected_total_cents", 1490);
        Approval approval = json.readValue(mvc.perform(request("checkout", start)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(), Approval.class);
        var unit = unit("14.90");
        when(paypal.getOrder(pp)).thenReturn(approved(unit));
        mvc.perform(request("review", approval)).andExpect(status().isOk())
                .andExpect(jsonPath("$.requires_shipping").value(true)).andExpect(jsonPath("$.shipping_complete").value(false));
        mvc.perform(request("prepare", new Confirm(approval, "buyer@example.com", destination))).andExpect(status().isConflict());
        assertThat(orders.findByOrderNo(orderNo)).isEmpty();
        verify(paypal, never()).capture(anyString());
        unit.put("shipping", destination.toPaypal());
        mvc.perform(request("prepare", new Confirm(approval, "buyer@example.com", destination))).andExpect(status().isOk());
        assertThat(reload().getShippingAddress()).isEqualTo("10 Green Way, Unit 5, Seattle, WA, 98101");
        assertThat(reload().getCustomerName()).isEqualTo("Receiver");
        assertThat(reload().getCountry()).isEqualTo("US");
        assertThat(reload().getDiscountCents()).isEqualTo(110);
        assertThat(reload().getShippingCents()).isEqualTo(500);
    }

    @Test
    void manualShippingIsPassedToPaypalAndCannotBeReplacedByTheBrowser() throws Exception {
        Start start = new Start(List.of(line(physical)), null, 1500, destination);
        Approval approval = checkout.start(start, null);
        verify(paypal).createOrder(any(), eq(destination), eq(true));
        var unit = unit("15.00");
        unit.put("shipping", destination.toPaypal());
        when(paypal.getOrder(pp)).thenReturn(approved(unit));
        mvc.perform(request("review", approval)).andExpect(jsonPath("$.shipping.postal_code").value("98101"))
                .andExpect(jsonPath("$.shipping.line1").value("10 Green Way"));
        var changed = new ShippingAddress("Other", "Address", "", "New York", "NY", "10001", "US");
        mvc.perform(request("prepare", new Confirm(approval, "buyer@example.com", changed))).andExpect(status().isConflict());
        assertThat(orders.findByOrderNo(orderNo)).isEmpty();
        verify(paypal, never()).capture(anyString());
    }

    @Test
    void sessionIsPrivateExpiresAndBelongsToTheSignedInCustomer() throws Exception {
        User user = new User();
        user.setEmail(UUID.randomUUID() + "@example.com");
        user.setFullName("Test");
        user.setPasswordHash("unused");
        User saved = users.save(user);
        String auth = "Bearer " + jwt.generateToken(saved);
        Start start = new Start(List.of(line(physical)), null, 1500, null);
        Approval approval = json.readValue(mvc.perform(request("checkout", start).header("Authorization", auth))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString(), Approval.class);
        mvc.perform(request("review", approval)).andExpect(status().isNotFound());
        mvc.perform(request("review", new Approval(UUID.randomUUID(), pp)).header("Authorization", auth))
                .andExpect(status().isNotFound());
        mvc.perform(request("review", new Approval(approval.checkoutKey(), "other")).header("Authorization", auth))
                .andExpect(status().isNotFound());
        verify(paypal, never()).getOrder(anyString());
        var unit = unit("15.00");
        unit.put("shipping", destination.toPaypal());
        when(paypal.getOrder(pp)).thenReturn(approved(unit));
        mvc.perform(request("prepare", new Confirm(approval, saved.getEmail(), destination)).header("Authorization", auth))
                .andExpect(status().isOk());
        assertThat(reload().getUserId()).isEqualTo(saved.getId());
        jdbc.update("update paypal_checkouts set expires_at=now() - interval '1 second' where checkout_key=?", approval.checkoutKey());
        mvc.perform(request("review", approval).header("Authorization", auth)).andExpect(status().isNotFound());
    }

    @Test
    void simultaneousConfirmRequestsCreateOnlyOneOrder() throws Exception {
        Approval approval = start(digital);
        when(paypal.getOrder(pp)).thenReturn(approved(unit("1")));
        Confirm confirm = new Confirm(approval, "guest@example.com", null);
        var pool = Executors.newFixedThreadPool(2);
        try {
            var first = pool.submit(() -> checkout.prepare(confirm, null));
            var second = pool.submit(() -> checkout.prepare(confirm, null));
            Prepared result = first.get(10, TimeUnit.SECONDS);
            assertThat(second.get(10, TimeUnit.SECONDS)).isEqualTo(result);
            assertThat(result.orderNo()).isEqualTo(orderNo);
        } finally {
            pool.shutdownNow();
        }
        assertThat(reload().getPaypalOrderId()).isEqualTo(pp);
        assertThatThrownBy(() -> checkout.prepare(new Confirm(approval, "changed@example.com", null), null))
                .isInstanceOf(ApiException.class);
        assertThat(reload().getCustomerEmail()).isEqualTo("guest@example.com");
        verify(paypal, never()).capture(anyString());
        verifyNoInteractions(mail);
    }

    @Test
    void noBillingFallbackAndNoPaymentWithoutNotificationEmail() throws Exception {
        Approval approval = start(physical);
        Map<String, Object> details = new HashMap<>(approved(unit("15")));
        details.put("payer", Map.of("address", destination.toPaypal().get("address")));
        details.put("payment_source", Map.of("card", Map.of("billing_address", destination.toPaypal().get("address"))));
        when(paypal.getOrder(pp)).thenReturn(details);
        mvc.perform(request("review", approval)).andExpect(jsonPath("$.email").value(""))
                .andExpect(jsonPath("$.shipping_complete").value(false))
                .andExpect(jsonPath("$.shipping.line1").value(""));
        mvc.perform(request("prepare", new Confirm(approval, "not-email", null))).andExpect(status().isBadRequest());
        assertThat(orders.findByOrderNo(orderNo)).isEmpty();
    }

    @Test
    void malformedCartAndChangedPricesFailBeforeApproval() throws Exception {
        mvc.perform(request("checkout", Map.of("expected_total_cents", 100))).andExpect(status().isBadRequest());
        assertThatThrownBy(() -> checkout.start(new Start(List.of(line(physical)), null, 1, null), null))
                .isInstanceOf(ApiException.class).hasMessageContaining("price changed");
        assertThatThrownBy(() -> checkout.start(new Start(List.of(line(physical), line(physical)), null, 2500, null), null))
                .isInstanceOf(ApiException.class).hasMessageContaining("Duplicate");
        verify(paypal, never()).createOrder(any(), any(), eq(true));
        Approval approval = start(digital);
        when(paypal.getOrder(pp)).thenReturn(approved(unit("1.00")));
        digital.setPriceCents(120);
        products.save(digital);
        mvc.perform(request("prepare", new Confirm(approval, "guest@example.com", null))).andExpect(status().isConflict());
        assertThat(orders.findByOrderNo(orderNo)).isEmpty();
        verify(paypal, never()).capture(anyString());
    }

    @Test
    void approvalMustMatchTheBoundOrderAmountAndCurrency() throws Exception {
        Approval approval = start(digital);
        var wrongOrder = unit("1");
        wrongOrder.put("reference_id", "PF-OTHER");
        var wrongCustom = unit("1");
        wrongCustom.put("custom_id", "other");
        var wrongCurrency = unit("1");
        wrongCurrency.put("amount", Map.of("currency_code", "EUR", "value", "1"));
        var created = new HashMap<>(approved(unit("1")));
        created.put("status", "CREATED");
        var wrongId = new HashMap<>(approved(unit("1")));
        wrongId.put("id", "other");
        for (var response : List.of(approved(unit("0.01")), approved(wrongOrder), approved(wrongCustom), approved(wrongCurrency), created, wrongId)) {
            when(paypal.getOrder(pp)).thenReturn(response);
            mvc.perform(request("prepare", new Confirm(approval, "guest@example.com", null))).andExpect(status().isConflict());
        }
        when(paypal.getOrder(pp)).thenThrow(new ResourceAccessException("timeout"));
        mvc.perform(request("review", approval)).andExpect(status().isServiceUnavailable());
        assertThat(orders.findByOrderNo(orderNo)).isEmpty();
        verify(paypal, never()).capture(anyString());
    }

    @Test
    void legacyOrdersStillRequirePhysicalDeliveryButCanOmitDigitalAddresses() throws Exception {
        for (Product product : List.of(physical, digital)) {
            var body = Map.of("payment_method", "paypal", "customer", Map.of("email", "contact@example.com"),
                    "items", List.of(line(product)));
            mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)))
                    .andExpect(product.isRequiresShipping() ? status().isBadRequest() : status().isCreated());
        }
    }

    private Approval start(Product product) throws Exception {
        var start = new Start(List.of(line(product)), null, product.isRequiresShipping() ? 1500 : 100, null);
        return json.readValue(mvc.perform(request("checkout", start)).andExpect(status().isOk())
                .andExpect(jsonPath("$.checkout_key").isString()).andExpect(jsonPath("$.paypal_order_id").value(pp))
                .andReturn().getResponse().getContentAsString(), Approval.class);
    }

    private MockHttpServletRequestBuilder request(String path, Object body) throws Exception {
        return post("/api/payments/paypal/" + path).contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(body));
    }

    private Map<String, Object> unit(String amount) {
        return new HashMap<>(Map.of("reference_id", orderNo, "custom_id", orderNo,
                "amount", Map.of("currency_code", "USD", "value", amount)));
    }

    private Map<String, Object> approved(Map<String, Object> unit) {
        return Map.of("id", pp, "status", "APPROVED", "purchase_units", List.of(unit),
                "payer", Map.of("email_address", "payer@example.com"));
    }

    private Order reload() {
        return orders.findByOrderNo(orderNo).orElseThrow();
    }

    private Product product(boolean ships, int cents) {
        Product p = new Product();
        BeanUtils.copyProperties(products.findAll().get(0), p, "id", "slug");
        p.setSlug("checkout-" + UUID.randomUUID());
        p.setStock(1);
        p.setPriceCents(cents);
        p.setRequiresShipping(ships);
        p.setStatus(Product.ProductStatus.active);
        return products.save(p);
    }

    private static OrderItemRequest line(Product p) {
        return new OrderItemRequest(p.getSlug(), 1);
    }
}
