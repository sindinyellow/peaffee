package com.peaffee.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String baseUrl,
        String uploadDir,
        String adminNotifyEmail,
        String mailFrom,
        Admin admin,
        Shipping shipping,
        R2 r2
) {
    public record Admin(String email, String password, String name) {}
    public record Shipping(int flatCents, int freeThresholdCents) {}
    public record R2(String endpoint, String bucket, String customDomain, String accessKeyId, String secretAccessKey) {}
}
