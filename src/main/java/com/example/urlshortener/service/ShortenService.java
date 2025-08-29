package com.example.urlshortener.service;

import com.example.urlshortener.domain.ShortUrl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.Instant;

@Service
public class ShortenService {
    private final ShortUrlRepository repository;
    private final CodeGenerator codeGenerator;
    private final int maxRetries;

    public ShortenService(ShortUrlRepository repository,
                          CodeGenerator codeGenerator,
                          @Value("${app.id.max-retries}") int maxRetries) {
        this.repository = repository;
        this.codeGenerator = codeGenerator;
        this.maxRetries = maxRetries;
    }

    public ShortUrl shorten(String requestedAlias, String longUrl, String apiKey) {
        validateUrl(longUrl);
        String code;
        boolean custom = false;
        if (requestedAlias != null && !requestedAlias.isBlank()) {
            code = requestedAlias.trim();
            custom = true;
            if (repository.existsByCode(code)) {
                throw new IllegalArgumentException("Alias already exists");
            }
        } else {
            code = generateUniqueCode();
        }
        ShortUrl s = new ShortUrl(code, longUrl, Instant.now(), apiKey, custom, 0L);
        return repository.save(s);
    }

    private String generateUniqueCode() {
        for (int i = 0; i < maxRetries; i++) {
            String c = codeGenerator.generate();
            if (!repository.existsByCode(c)) {
                return c;
            }
        }
        throw new IllegalStateException("Failed to generate unique code after retries");
    }

    private void validateUrl(String url) {
        try {
            URI u = new URI(url);
            if (u.getScheme() == null || !(u.getScheme().equalsIgnoreCase("http") || u.getScheme().equalsIgnoreCase("https"))) {
                throw new IllegalArgumentException("Only http/https URLs supported");
            }
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Invalid URL");
        }
    }
}
