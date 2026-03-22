package com.enterprise.rag.module.ollama;

import com.enterprise.rag.properties.RagProperties;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * 本地 Ollama 调用保护：信号量限制并发 +（可选）Resilience4j 令牌桶限流。
 */
public final class OllamaCallGate {

    private final java.util.concurrent.Semaphore semaphore;
    private final RateLimiter rateLimiter;
    private final boolean rateLimitEnabled;

    public OllamaCallGate(RagProperties properties) {
        RagProperties.Ollama ollama = properties.getOllama();
        int permits = Math.max(1, ollama.getMaxConcurrentRequests());
        this.semaphore = new java.util.concurrent.Semaphore(permits);
        RagProperties.Ollama.RateLimit rl = ollama.getRateLimit();
        this.rateLimitEnabled = rl.isEnabled();
        if (this.rateLimitEnabled) {
            RateLimiterConfig config = RateLimiterConfig.custom()
                    .limitRefreshPeriod(Duration.ofMillis(Math.max(1L, rl.getPeriodMillis())))
                    .limitForPeriod(Math.max(1, rl.getLimitForPeriod()))
                    .timeoutDuration(Duration.ofMinutes(2))
                    .build();
            this.rateLimiter = RateLimiter.of("ollama", config);
        } else {
            this.rateLimiter = null;
        }
    }

    public <T> T execute(Supplier<T> supplier) {
        Supplier<T> gated = () -> {
            try {
                semaphore.acquire();
                try {
                    return supplier.get();
                } finally {
                    semaphore.release();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted waiting for Ollama permit", e);
            }
        };
        if (rateLimitEnabled) {
            return RateLimiter.decorateSupplier(rateLimiter, gated).get();
        }
        return gated.get();
    }
}
