package com.example.urlshortener.service;

import com.example.urlshortener.domain.ShortUrl;
import com.github.benmanes.caffeine.cache.Cache;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RedirectService {
    private final ShortUrlRepository repository;
    private final Cache<String,String> cache;

    public RedirectService(ShortUrlRepository repository, Cache<String, String> cache) {
        this.repository = repository;
        this.cache = cache;
    }

    public Optional<String> resolve(String code) {
        String cached = cache.getIfPresent(code);
        if (cached != null) return Optional.of(cached);
        return repository.findByCode(code).map(s -> {
            cache.put(code, s.longUrl());
            repository.incrementClickCount(code); // simple sync increment
            return s.longUrl();
        });
    }
}
