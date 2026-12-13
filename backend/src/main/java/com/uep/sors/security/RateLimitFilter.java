package com.uep.sors.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Governance: limits login, OTP and registration calls to N per minute per IP address.
 * Counters live in Redis (shared by every app instance); without Redis an in-memory map is used.
 */
@Slf4j
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Set<String> LIMITED_PATHS = Set.of(
            "/api/auth/login", "/api/auth/verify-login", "/api/auth/resend-otp",
            "/api/auth/register", "/api/auth/verify-register");

    private final ObjectProvider<StringRedisTemplate> redis;
    private final boolean redisEnabled;
    private final int perMinute;
    private final Map<String, AtomicInteger> memory = new ConcurrentHashMap<>();

    public RateLimitFilter(ObjectProvider<StringRedisTemplate> redis,
                           @Value("${REDIS_URL:}") String redisUrl,
                           @Value("${sors.ratelimit.per-minute:5}") int perMinute) {
        this.redis = redis;
        this.redisEnabled = redisUrl != null && !redisUrl.isBlank();
        this.perMinute = perMinute;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"POST".equalsIgnoreCase(request.getMethod()) || !LIMITED_PATHS.contains(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long minute = System.currentTimeMillis() / 60_000;
        String key = "sors::ratelimit:" + clientIp(request) + ":" + request.getRequestURI() + ":" + minute;
        long count = increment(key, minute);
        if (count > perMinute) {
            log.warn("Rate limit exceeded on {} ({} requests this minute)", request.getRequestURI(), count);
            response.setStatus(429);
            response.setContentType("application/json");
            response.getWriter().write("{\"success\":false,\"message\":\"Too many attempts. Please wait a minute and try again.\",\"timestamp\":\""
                    + LocalDateTime.now() + "\"}");
            return;
        }
        chain.doFilter(request, response);
    }

    private long increment(String key, long minute) {
        if (redisEnabled) {
            try {
                StringRedisTemplate t = redis.getObject();
                Long value = t.opsForValue().increment(key);
                if (value != null && value == 1L) t.expire(key, Duration.ofSeconds(70));
                if (value != null) return value;
            } catch (Exception e) {
                log.warn("Redis rate limiter unavailable ({}); using in-memory counter", e.getMessage());
            }
        }
        memory.keySet().removeIf(k -> !k.endsWith(":" + minute));
        return memory.computeIfAbsent(key, k -> new AtomicInteger()).incrementAndGet();
    }

    private static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) return forwarded.split(",")[0].trim();
        return request.getRemoteAddr();
    }
}
