package com.example.urlshortener.config;

import com.example.urlshortener.service.CodeGenerator;
import com.example.urlshortener.service.RateLimiter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.github.benmanes.caffeine.cache.Caffeine;

import java.time.Duration;

@Configuration
public class AppConfig {

    @Bean
    public CodeGenerator codeGenerator(@Value("${app.id.code-length}") int len) {
        return new CodeGenerator(len);
    }

    @Bean
    public com.github.benmanes.caffeine.cache.Cache<String, String> urlCache() {
        return Caffeine.newBuilder()
                .maximumSize(1_000_000)
                .expireAfterAccess(Duration.ofHours(24))
                .recordStats()
                .build();
    }

    @Bean
    public RateLimiter shortenRateLimiter(
            @Value("${app.rate-limit.shorten.capacity}") int capacity,
            @Value("${app.rate-limit.shorten.refill-per-minute}") int refillPerMinute,
            MeterRegistry registry) {
        RateLimiter limiter = new RateLimiter(capacity, refillPerMinute);
        // Expose a gauge for demo (approx bucket count size)
        registry.gauge("rate_limiter_keys", limiter, l -> l == null ? 0 : 1); // simplistic
        return limiter;
    }
}
