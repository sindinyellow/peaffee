package com.peaffee.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.peaffee.config.PaypalProperties;
import com.peaffee.exception.ApiException;
import com.peaffee.service.PaymentService;
import com.peaffee.service.PaypalService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.nio.charset.StandardCharsets;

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
    private final PaymentController controller = new PaymentController(paypalService, paymentService, null,
            new PaypalProperties("sandbox", "id", "secret", "HOOK"), null, new ObjectMapper());

    @Test
    void verifiedCaptureFinalizesOrder() throws Exception {
        when(paypalService.verifyWebhook(any(), anyString())).thenReturn(true);
        assertThat(send()).isEqualTo(200);
        verify(paymentService).finalizeOrderPayment("PF-1", null, "CAP-1");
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

    private int send() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContent(("{\"event_type\":\"PAYMENT.CAPTURE.COMPLETED\","
                + "\"resource\":{\"id\":\"CAP-1\",\"custom_id\":\"PF-1\"}}").getBytes(StandardCharsets.UTF_8));
        return controller.webhook(request).getStatusCode().value();
    }
}
