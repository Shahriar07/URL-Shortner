package com.example.urlshortener.web;

import com.example.urlshortener.service.ShortUrlRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final ShortUrlRepository repository;

    public AnalyticsController(ShortUrlRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/{code}")
    public ResponseEntity<?> stats(@PathVariable String code) {
        return repository.findByCode(code)
                .<ResponseEntity<?>>map(s -> ResponseEntity.ok(Map.of(
                        "code", s.code(),
                        "longUrl", s.longUrl(),
                        "clickCount", s.clickCount(),
                        "createdAt", s.createdAt().toString(),
                        "customAlias", s.customAlias()
                )))
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "not_found")));
    }
}
