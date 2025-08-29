package com.example.urlshortener.service;

import com.github.benmanes.caffeine.cache.Cache;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RedirectService {
    private final ShortUrlRepository repository;
    private final Cache<String,String> cache;
    private final MeterRegistry registry;

    public RedirectService(ShortUrlRepository repository, Cache<String, String> cache, MeterRegistry registry) {
        this.repository = repository;
        this.cache = cache;
        this.registry = registry;
    }

    public Optional<String> resolve(String code) {
        String cached = cache.getIfPresent(code);
        if (cached != null) {
            registry.counter("url_redirect_requests_total", "status", "cache_hit").increment();
            return Optional.of(cached);
        }
        return repository.findByCode(code).map(s -> {
            cache.put(code, s.longUrl());
            repository.incrementClickCount(code); // simple sync increment
            registry.counter("url_redirect_requests_total", "status", "cache_miss").increment();
            return s.longUrl();
        });
    }
}
