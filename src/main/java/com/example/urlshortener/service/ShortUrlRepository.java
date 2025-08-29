package com.example.urlshortener.service;

import com.example.urlshortener.domain.ShortUrl;

import java.util.Optional;

public interface ShortUrlRepository {
    Optional<ShortUrl> findByCode(String code);
    boolean existsByCode(String code);
    ShortUrl save(ShortUrl shortUrl);
    void incrementClickCount(String code);
}
