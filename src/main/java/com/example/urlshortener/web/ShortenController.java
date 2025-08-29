package com.example.urlshortener.web;

import com.example.urlshortener.domain.ShortUrl;
import com.example.urlshortener.service.ShortenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ShortenController {

    private final ShortenService service;
    private final String baseUrl;

    public ShortenController(ShortenService service, @Value("${app.base-url}") String baseUrl) {
        this.service = service;
        this.baseUrl = baseUrl;
    }

    record ShortenRequest(String url, String alias) {}

    @PostMapping("/shorten")
    public ResponseEntity<?> shorten(@RequestBody ShortenRequest req, @RequestHeader("X-API-Key") String apiKey) {
        try {
            ShortUrl s = service.shorten(req.alias(), req.url(), apiKey);
            return ResponseEntity.ok(Map.of(
                    "code", s.code(),
                    "shortUrl", baseUrl + "/" + s.code(),
                    "longUrl", s.longUrl()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }
}
