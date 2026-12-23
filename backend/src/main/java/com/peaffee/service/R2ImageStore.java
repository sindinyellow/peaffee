package com.peaffee.service;

import com.peaffee.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import java.net.URI;
import java.util.stream.Stream;

/** Public images in Cloudflare R2. Never store private files (e.g. payment receipts) here. */
@Component
public class R2ImageStore {

    private static final Logger log = LoggerFactory.getLogger(R2ImageStore.class);

    private final S3Client s3;
    private final String bucket;
    private final String publicBase;

    public R2ImageStore(AppProperties app) {
        AppProperties.R2 c = app.r2();
        long set = Stream.of(c.endpoint(), c.bucket(), c.customDomain(), c.accessKeyId(), c.secretAccessKey())
                .filter(v -> v != null && !v.isBlank()).count();
        if (set == 0) {
            log.warn("R2_* not set — product images will be saved to the local upload directory");
            s3 = null;
            bucket = null;
            publicBase = null;
            return;
        }
        if (set < 5) {
            throw new IllegalStateException("Incomplete R2 config: set all of R2_ENDPOINT, R2_BUCKET, "
                    + "R2_CUSTOM_DOMAIN, R2_ACCESS_KEY_ID, R2_SECRET_ACCESS_KEY, or none");
        }
        bucket = c.bucket();
        publicBase = c.customDomain().replaceAll("/+$", "");
        if (!publicBase.startsWith("https://")) {
            throw new IllegalStateException("R2_CUSTOM_DOMAIN must start with https://");
        }
        s3 = S3Client.builder()
                .endpointOverride(URI.create(c.endpoint()))
                .region(Region.of("auto"))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(c.accessKeyId(), c.secretAccessKey())))
                // R2 needs path-style and unchunked bodies (per Cloudflare's Java example).
                .serviceConfiguration(b -> b.pathStyleAccessEnabled(true).chunkedEncodingEnabled(false))
                .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
                .httpClientBuilder(UrlConnectionHttpClient.builder())
                .build();
    }

    public boolean enabled() {
        return s3 != null;
    }

    /** Upload under a never-reused key (cached for a year); returns the public URL. */
    public String put(String key, byte[] body, String contentType) {
        s3.putObject(r -> r.bucket(bucket).key(key).contentType(contentType)
                .cacheControl("public, max-age=31536000, immutable"), RequestBody.fromBytes(body));
        return publicBase + "/" + key;
    }
}
