package com.peaffee.service;

import com.peaffee.config.PaypalProperties;
import com.peaffee.dto.payment.ShippingAddress;
import com.peaffee.entity.Order;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class PaypalServiceTest {

    private static final String BASE = "https://paypal.test";
    // Unusual spacing, key order and number format must survive untouched.
    private static final String EVENT =
            "{\"id\":\"WH-1\",  \"event_type\":\"PAYMENT.CAPTURE.COMPLETED\", \"resource\":{\"z\":1.00,\"a\":\"\u00e9\"}}";

    @Test
    void sendsWebhookEventAsVerbatimJsonObject() {
        assertThat(verify("SUCCESS")).isTrue();
    }

    @Test
    void rejectsFailedVerification() {
        assertThat(verify("FAILURE")).isFalse();
    }

    @Test
    void ordersUsePaypalShippingManualShippingOrNoShipping() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(BASE + "/v1/oauth2/token"))
                .andRespond(withSuccess("{\"access_token\":\"t\",\"expires_in\":3600}", MediaType.APPLICATION_JSON));
        String context = "$.payment_source.paypal.experience_context.";
        for (String mode : new String[]{"GET_FROM_FILE", "SET_PROVIDED_ADDRESS", "NO_SHIPPING"}) {
            var expectation = server.expect(requestTo(BASE + "/v2/checkout/orders"))
                    .andExpect(method(HttpMethod.POST)).andExpect(header("PayPal-Request-Id", "create-PF-" + mode))
                    .andExpect(jsonPath(context + "shipping_preference").value(mode))
                    .andExpect(jsonPath(context + "user_action").value("CONTINUE"))
                    .andExpect(jsonPath("$.purchase_units[0].amount.value").value("1.00"))
                    .andExpect(jsonPath("$.purchase_units[0].custom_id").value("PF-" + mode));
            if ("SET_PROVIDED_ADDRESS".equals(mode)) {
                expectation.andExpect(jsonPath("$.purchase_units[0].shipping.name.full_name").value("Receiver"))
                        .andExpect(jsonPath("$.purchase_units[0].shipping.address.country_code").value("US"))
                        .andExpect(jsonPath("$.purchase_units[0].shipping.address.admin_area_2").value("Seattle"))
                        .andExpect(jsonPath("$.purchase_units[0].shipping.address.postal_code").value("98101"));
            } else {
                expectation.andExpect(jsonPath("$.purchase_units[0].shipping").doesNotExist());
            }
            expectation.andRespond(withSuccess("{\"id\":\"PP1\"}", MediaType.APPLICATION_JSON));
        }
        var service = new PaypalService(builder.build(), new PaypalProperties("sandbox", "id", "secret", "HOOK"));
        var order = new Order();
        order.setOrderNo("PF-GET_FROM_FILE");
        order.setTotalCents(100);
        service.createOrder(order, null, true);
        var missing = new ShippingAddress("Receiver", "10 Green Way", "", "Seattle", "WA", "", "US");
        assertThatThrownBy(() -> service.createOrder(order, missing, true)).hasMessageContaining("Incomplete");
        var address = new ShippingAddress("Receiver", "10 Green Way", "", "Seattle", "WA", "98101", "us");
        order.setOrderNo("PF-SET_PROVIDED_ADDRESS");
        service.createOrder(order, address, true);
        order.setOrderNo("PF-NO_SHIPPING");
        order.setRequiresShipping(false);
        service.createOrder(order, address, true);
        server.verify();
    }

    @Test
    void requestsFullCaptureWithStableIdAndQueriesUsingGet() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(BASE + "/v1/oauth2/token"))
                .andRespond(withSuccess("{\"access_token\":\"t\",\"expires_in\":3600}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(BASE + "/v2/checkout/orders/PP1/capture"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer t"))
                .andExpect(header("Prefer", "return=representation"))
                .andExpect(header("PayPal-Request-Id", "capture-PP1"))
                .andRespond(withSuccess("{\"id\":\"PP1\",\"status\":\"COMPLETED\"}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(BASE + "/v2/checkout/orders/PP1"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer t"))
                .andRespond(withSuccess("{\"id\":\"PP1\",\"purchase_units\":[]}", MediaType.APPLICATION_JSON));

        PaypalService service = new PaypalService(builder.build(),
                new PaypalProperties("sandbox", "id", "secret", "HOOK"));
        assertThat(service.capture("PP1")).containsEntry("status", "COMPLETED");
        assertThat(service.getOrder("PP1")).containsKey("purchase_units");
        server.verify();
    }

    @Test
    void refundsFullCapture() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(BASE + "/v1/oauth2/token"))
                .andRespond(withSuccess("{\"access_token\":\"t\",\"expires_in\":3600}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(BASE + "/v2/payments/captures/CAP-1/refund"))
                .andExpect(content().json("{}", true))
                .andRespond(withSuccess("{\"id\":\"R-1\",\"status\":\"COMPLETED\"}", MediaType.APPLICATION_JSON));

        PaypalService service = new PaypalService(builder.build(),
                new PaypalProperties("sandbox", "id", "secret", "HOOK"));
        assertThat(service.refund("CAP-1")).containsEntry("status", "COMPLETED");
        server.verify();
    }

    private boolean verify(String status) {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE);
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(BASE + "/v1/oauth2/token"))
                .andRespond(withSuccess("{\"access_token\":\"t\",\"expires_in\":3600}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(BASE + "/v1/notifications/verify-webhook-signature"))
                .andExpect(jsonPath("$.webhook_event.id").value("WH-1"))
                .andExpect(jsonPath("$.webhook_id").value("HOOK"))
                .andExpect(jsonPath("$.transmission_id").value("tx"))
                .andExpect(content().string(containsString("\"webhook_event\":" + EVENT)))
                .andRespond(withSuccess("{\"verification_status\":\"" + status + "\"}", MediaType.APPLICATION_JSON));

        PaypalService service = new PaypalService(builder.build(),
                new PaypalProperties("sandbox", "id", "secret", "HOOK"));
        boolean valid = service.verifyWebhook(Map.of("paypal-transmission-id", "tx"), EVENT);
        server.verify();
        return valid;
    }
}
