package com.enterprise.rag.security;

import com.enterprise.rag.properties.RagSecurityProperties;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

/**
 * HTTP 层令牌桶限流：已登录按用户名，匿名接口按 IP（与 Ollama 侧限流互补）。
 */
public class HttpRateLimitFilter extends OncePerRequestFilter {

    private final RagSecurityProperties securityProperties;
    private final ConcurrentHashMap<String, Bucket> cache = new ConcurrentHashMap<>();

    public HttpRateLimitFilter(RagSecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }
        RagSecurityProperties.HttpRateLimit cfg = securityProperties.getHttpRateLimit();
        if (!cfg.isEnabled()) {
            filterChain.doFilter(request, response);
            return;
        }

        String key = resolveKey(request);
        int perMinute = resolveCapacity(request, cfg);
        Bucket bucket = cache.computeIfAbsent(key + ":" + perMinute, k -> newBucket(perMinute));
        if (!bucket.tryConsume(1)) {
            response.setStatus(429);
            response.setContentType("application/json;charset=UTF-8");
            String body = "{\"code\":429,\"message\":\"请求过于频繁，请稍后再试\",\"data\":null}";
            response.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
            return;
        }
        filterChain.doFilter(request, response);
    }

    private String resolveKey(HttpServletRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getName() != null && !"anonymousUser".equals(auth.getName())) {
            return "user:" + auth.getName();
        }
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isBlank()) {
            return "ip:" + ip.split(",")[0].trim();
        }
        return "ip:" + request.getRemoteAddr();
    }

    private int resolveCapacity(HttpServletRequest request, RagSecurityProperties.HttpRateLimit cfg) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getName() != null && !"anonymousUser".equals(auth.getName())) {
            return Math.max(1, cfg.getAuthenticatedPerMinute());
        }
        return Math.max(1, cfg.getAnonymousPerMinute());
    }

    private static Bucket newBucket(int perMinute) {
        Bandwidth limit = Bandwidth.classic(perMinute, Refill.intervally(perMinute, Duration.ofMinutes(1)));
        return Bucket.builder().addLimit(limit).build();
    }
}
