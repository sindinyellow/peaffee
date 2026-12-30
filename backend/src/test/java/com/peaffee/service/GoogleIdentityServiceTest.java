package com.peaffee.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.auth.oauth2.GooglePublicKeysManager;
import com.peaffee.exception.ApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.Signature;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Runs the real Google verifier; only the download of Google's public keys is replaced. */
class GoogleIdentityServiceTest {

    private static final String CLIENT_ID = "shop.apps.googleusercontent.com";

    private final GooglePublicKeysManager googleKeys = mock(GooglePublicKeysManager.class);
    private KeyPair google;
    private GoogleIdentityService service;

    @BeforeEach
    void setUp() throws Exception {
        google = newKeyPair();
        when(googleKeys.getPublicKeys()).thenReturn(List.of(google.getPublic()));
        service = new GoogleIdentityService(new GoogleIdTokenVerifier.Builder(googleKeys)
                .setIssuers(List.of("accounts.google.com", "https://accounts.google.com"))
                .setAudience(List.of(CLIENT_ID)).build());
    }

    @Test
    void tokenSignedByGoogleIsAccepted() throws Exception {
        assertThat(service.verify(token(google.getPrivate(), CLIENT_ID, true, 3600)))
                .isEqualTo(new GoogleIdentityService.GoogleUser("admin@example.com", "Ada"));
    }

    @Test
    void forgedSignatureIsRejected() throws Exception {
        assertStatus(401, token(newKeyPair().getPrivate(), CLIENT_ID, true, 3600));
    }

    @Test
    void missingSignatureIsRejected() throws Exception {
        String signed = token(google.getPrivate(), CLIENT_ID, true, 3600);
        assertStatus(401, signed.substring(0, signed.lastIndexOf('.') + 1));
        assertStatus(401, signed.substring(0, signed.lastIndexOf('.')));
    }

    @Test
    void tokenForAnotherSiteIsRejected() throws Exception {
        assertStatus(401, token(google.getPrivate(), "other.apps.googleusercontent.com", true, 3600));
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        assertStatus(401, token(google.getPrivate(), CLIENT_ID, true, -3600));
    }

    @Test
    void unverifiedEmailIsRejected() throws Exception {
        assertStatus(401, token(google.getPrivate(), CLIENT_ID, false, 3600));
    }

    @Test
    void garbageIsRejected() {
        assertStatus(401, "not-a-token");
        assertStatus(401, "a.b.c");
    }

    /** The old code trusted the unverified token in exactly this case. */
    @Test
    void unreachableGoogleRefusesSignIn() throws Exception {
        when(googleKeys.getPublicKeys()).thenThrow(new IOException("Connect timed out"));
        assertStatus(503, token(newKeyPair().getPrivate(), CLIENT_ID, true, 3600));
    }

    @Test
    void missingClientIdRefusesSignIn() throws Exception {
        service = new GoogleIdentityService("");
        assertStatus(503, token(google.getPrivate(), CLIENT_ID, true, 3600));
    }

    private void assertStatus(int status, String credential) {
        assertThatThrownBy(() -> service.verify(credential)).isInstanceOfSatisfying(ApiException.class,
                e -> assertThat(e.getStatus()).isEqualTo(status));
    }

    private static KeyPair newKeyPair() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    private static String token(PrivateKey key, String audience, boolean emailVerified, long expiresIn) throws Exception {
        long now = Instant.now().getEpochSecond();
        String content = encode("{\"alg\":\"RS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8)) + "."
                + encode(("{\"iss\":\"https://accounts.google.com\",\"aud\":\"" + audience + "\",\"sub\":\"1\","
                + "\"email\":\"Admin@Example.com\",\"email_verified\":" + emailVerified + ",\"name\":\"Ada\","
                + "\"iat\":" + (now - 7200) + ",\"exp\":" + (now + expiresIn) + "}").getBytes(StandardCharsets.UTF_8));
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(key);
        signature.update(content.getBytes(StandardCharsets.US_ASCII));
        return content + "." + encode(signature.sign());
    }

    private static String encode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
