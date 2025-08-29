package com.example.urlshortener.domain;

import java.time.Instant;

public record ShortUrl(
        String code,
        String longUrl,
        Instant createdAt,
        String createdByKey,
        boolean customAlias,
        long clickCount
) {
    public ShortUrl incrementClick() {
        return new ShortUrl(code, longUrl, createdAt, createdByKey, customAlias, clickCount + 1);
    }
}
