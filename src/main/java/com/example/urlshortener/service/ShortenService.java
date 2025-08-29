package com.example.urlshortener.service;

import com.example.urlshortener.domain.ShortUrl;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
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
    private final MeterRegistry registry;
    private final Timer shortenTimer;

    public ShortenService(ShortUrlRepository repository,
                          CodeGenerator codeGenerator,
                          @Value("${app.id.max-retries}") int maxRetries,
                          MeterRegistry registry) {
        this.repository = repository;
        this.codeGenerator = codeGenerator;
        this.maxRetries = maxRetries;
        this.registry = registry;
        this.shortenTimer = registry.timer("url_shorten_latency_seconds");
    }

    public ShortUrl shorten(String requestedAlias, String longUrl, String apiKey) {
        long start = System.nanoTime();
        try {
            validateUrl(longUrl);
            String code;
            boolean custom = false;
            if (requestedAlias != null && !requestedAlias.trim().isEmpty()) {
                code = requestedAlias.trim();
                custom = true;
                if (repository.existsByCode(code)) {
                    registry.counter("url_shorten_requests_total", "status", "alias_conflict").increment();
                    throw new IllegalArgumentException("Alias already exists");
                }
            } else {
                code = generateUniqueCode();
            }
            ShortUrl s = new ShortUrl(code, longUrl, Instant.now(), apiKey, custom, 0L);
            ShortUrl saved = repository.save(s);
            registry.counter("url_shorten_requests_total", "status", "success").increment();
            return saved;
        } catch (IllegalArgumentException | IllegalStateException e) {
            registry.counter("url_shorten_requests_total", "status", "error").increment();
            throw e;
        } finally {
            shortenTimer.record(System.nanoTime() - start, java.util.concurrent.TimeUnit.NANOSECONDS);
        }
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
