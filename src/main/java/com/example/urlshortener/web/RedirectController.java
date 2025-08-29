package com.example.urlshortener.web;

import com.example.urlshortener.service.RedirectService;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RedirectController {
    private final RedirectService redirectService;
    private final MeterRegistry registry;

    public RedirectController(RedirectService redirectService, MeterRegistry registry) {
        this.redirectService = redirectService;
        this.registry = registry;
    }

    @GetMapping("/{code}")
    public ResponseEntity<?> redirect(@PathVariable String code) {
        return redirectService.resolve(code)
                .<ResponseEntity<?>>map(url -> {
                    registry.counter("url_redirect_requests_total", "status", "success").increment();
                    return ResponseEntity.status(301)
                            .header(HttpHeaders.LOCATION, url)
                            .build();
                })
                .orElseGet(() -> {
                    registry.counter("url_redirect_requests_total", "status", "not_found").increment();
                    return ResponseEntity.status(404).body("Not found");
                });
    }
}
