package com.peaffee.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.peaffee.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;

/**
 * Turns a Google ID token into a trusted identity. A token counts only if Google signed it, it was
 * issued for our client id and it has not expired. When that cannot be checked, sign-in fails:
 * never read the claims of an unverified token, anyone can write those.
 */
@Service
public class GoogleIdentityService {

    private static final Logger log = LoggerFactory.getLogger(GoogleIdentityService.class);

    public record GoogleUser(String email, String name) {}

    /** Null when no client id is configured. Shared, because it caches Google's public keys. */
    private final GoogleIdTokenVerifier verifier;

    @Autowired
    public GoogleIdentityService(@Value("${google.client-id:${GOOGLE_CLIENT_ID:}}") String clientId) {
        this(clientId == null || clientId.isBlank() ? null
                : new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                        .setIssuers(List.of("accounts.google.com", "https://accounts.google.com"))
                        .setAudience(List.of(clientId.trim()))
                        .build());
    }

    GoogleIdentityService(GoogleIdTokenVerifier verifier) {
        this.verifier = verifier;
    }

    public GoogleUser verify(String credential) {
        if (verifier == null) {
            throw ApiException.serviceUnavailable("Google sign-in is not configured");
        }
        GoogleIdToken token;
        try {
            token = GoogleIdToken.parse(GsonFactory.getDefaultInstance(), credential);
        } catch (IOException | RuntimeException e) {
            throw ApiException.unauthorized("Google authentication failed");
        }
        boolean valid;
        try {
            valid = verifier.verify(token);
        } catch (IOException e) {
            log.error("Could not fetch Google's public keys; Google sign-in refused", e);
            throw ApiException.serviceUnavailable("Google sign-in is temporarily unavailable. Please try again.");
        } catch (GeneralSecurityException e) {
            log.warn("Google ID token rejected: {}", e.getMessage());
            valid = false;
        }
        GoogleIdToken.Payload payload = token.getPayload();
        if (!valid || payload.getEmail() == null || !Boolean.TRUE.equals(payload.getEmailVerified())) {
            throw ApiException.unauthorized("Google authentication failed");
        }
        String email = payload.getEmail().trim().toLowerCase();
        Object name = payload.get("name");
        return new GoogleUser(email, name == null ? email.split("@")[0] : name.toString());
    }
}
