package com.example.urlshortener.web;

import com.example.urlshortener.service.RedirectService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RedirectController {
    private final RedirectService redirectService;

    public RedirectController(RedirectService redirectService) {
        this.redirectService = redirectService;
    }

    @GetMapping("/{code}")
    public ResponseEntity<?> redirect(@PathVariable String code) {
        return redirectService.resolve(code)
                .<ResponseEntity<?>>map(url -> ResponseEntity.status(301)
                        .header(HttpHeaders.LOCATION, url)
                        .build())
                .orElseGet(() -> ResponseEntity.status(404).body("Not found"));
    }
}
