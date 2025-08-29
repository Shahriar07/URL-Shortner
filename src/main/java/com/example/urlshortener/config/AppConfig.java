package com.example.urlshortener.config;

import com.example.urlshortener.service.CodeGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.github.benmanes.caffeine.cache.Caffeine;

import java.time.Duration;

@Configuration
public class AppConfig {

    @Bean
    public CodeGenerator codeGenerator(@Value("${app.id.code-length}") int len) {
        return new CodeGenerator(len);
    }

    @Bean
    public com.github.benmanes.caffeine.cache.Cache<String, String> urlCache() {
        return Caffeine.newBuilder()
                .maximumSize(1_000_000)
                .expireAfterAccess(Duration.ofHours(24))
                .recordStats()
                .build();
    }
}
