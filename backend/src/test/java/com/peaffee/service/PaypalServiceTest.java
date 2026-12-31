package com.peaffee.service;

import com.peaffee.config.PaypalProperties;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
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
