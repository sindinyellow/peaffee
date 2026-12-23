package com.peaffee.service;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CurrencyService {

    private static final long CACHE_TTL_MS = 21_600_000L; // 6 hours
    private static final Map<String, Double> DEFAULT_RATES = Map.of(
            "USD", 1.0,
            "EUR", 0.92,
            "GBP", 0.79,
            "CAD", 1.36,
            "AUD", 1.52,
            "JPY", 155.0,
            "CNY", 7.23
    );

    private final Map<String, Double> cachedRates = new ConcurrentHashMap<>(DEFAULT_RATES);
    private volatile long lastFetchedAt = 0L;
    private final RestClient restClient;

    public CurrencyService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    public Map<String, Object> getRates() {
        long now = System.currentTimeMillis();
        if (now - lastFetchedAt > CACHE_TTL_MS) {
            refreshRatesSilently();
        }
        Map<String, Object> result = new HashMap<>();
        result.put("base", "USD");
        result.put("rates", Collections.unmodifiableMap(cachedRates));
        result.put("timestamp", lastFetchedAt > 0L ? lastFetchedAt : now);
        return result;
    }

    @SuppressWarnings("unchecked")
    private synchronized void refreshRatesSilently() {
        long now = System.currentTimeMillis();
        if (now - lastFetchedAt <= CACHE_TTL_MS) {
            return;
        }
        try {
            Map<String, Object> response = restClient.get()
                    .uri("https://open.er-api.com/v6/latest/USD")
                    .retrieve()
                    .body(Map.class);
            if (response != null && response.containsKey("rates")) {
                Map<String, Object> rates = (Map<String, Object>) response.get("rates");
                for (String currency : DEFAULT_RATES.keySet()) {
                    if (rates.containsKey(currency) && rates.get(currency) instanceof Number num) {
                        cachedRates.put(currency, num.doubleValue());
                    }
                }
                lastFetchedAt = now;
            }
        } catch (Exception ignored) {
            lastFetchedAt = now - CACHE_TTL_MS + 3_600_000L;
        }
    }
}
