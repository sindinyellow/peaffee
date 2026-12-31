package com.peaffee.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper;
    private final ConcurrentHashMap<String, RateLimitWindow> limiters = new ConcurrentHashMap<>();

    public RateLimitingFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    private LimitRule matchRule(String method, String uri) {
        if (!"POST".equalsIgnoreCase(method)) {
            return null;
        }
        if ("/api/auth/login".equals(uri)) {
            return new LimitRule(5, 60_000L);
        }
        if ("/api/auth/register".equals(uri)) {
            return new LimitRule(5, 60_000L);
        }
        if ("/api/auth/forgot-password".equals(uri)) {
            return new LimitRule(3, 60_000L);
        }
        if ("/api/orders".equals(uri) || "/api/payments/paypal/checkout".equals(uri)
                || "/api/payments/paypal/create-order".equals(uri)) {
            return new LimitRule(10, 60_000L);
        }
        if ("/api/payments/paypal/status".equals(uri) || "/api/payments/paypal/capture".equals(uri)
                || "/api/payments/paypal/review".equals(uri) || "/api/payments/paypal/prepare".equals(uri)) {
            return new LimitRule(30, 60_000L);
        }
        if ("/api/inquiries".equals(uri)) {
            return new LimitRule(5, 60_000L);
        }
        return null;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        LimitRule rule = matchRule(method, uri);
        if (rule == null) {
            filterChain.doFilter(request, response);
            return;
        }

        String ip = extractClientIp(request);
        String key = ip + ":" + method + ":" + uri;
        long now = System.currentTimeMillis();
        if (limiters.size() > 10_000) {
            limiters.entrySet().removeIf(e -> e.getValue().isExpired(now, 120_000L));
        }

        RateLimitWindow window = limiters.compute(key, (k, existing) -> {
            if (existing != null && !existing.isExpired(now, rule.windowMs())) {
                existing.count.incrementAndGet();
                return existing;
            }
            return new RateLimitWindow(now);
        });

        if (window.count.get() > rule.maxRequests()) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Retry-After", "60");
            Map<String, Object> body = Map.of(
                    "status", HttpStatus.TOO_MANY_REQUESTS.value(),
                    "error", "Too many requests. Please slow down and try again later."
            );
            response.getWriter().write(objectMapper.writeValueAsString(body));
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String extractClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank() && !"unknown".equalsIgnoreCase(xff)) {
            return xff.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank() && !"unknown".equalsIgnoreCase(realIp)) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }

    private record LimitRule(int maxRequests, long windowMs) {}

    private static class RateLimitWindow {
        private final long windowStartMs;
        private final AtomicInteger count;

        RateLimitWindow(long now) {
            this.windowStartMs = now;
            this.count = new AtomicInteger(1);
        }

        boolean isExpired(long now, long windowMs) {
            return now - windowStartMs > windowMs;
        }
    }
}
