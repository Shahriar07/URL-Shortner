package com.example.urlshortener.service;

import com.example.urlshortener.domain.ShortUrl;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Repository
public class JdbcShortUrlRepository implements ShortUrlRepository {
    private final JdbcTemplate jdbcTemplate;
    private final Timer findTimer;
    private final Timer existsTimer;
    private final Timer saveTimer;
    private final Timer incrementTimer;

    public JdbcShortUrlRepository(JdbcTemplate jdbcTemplate, MeterRegistry registry) {
        this.jdbcTemplate = jdbcTemplate;
        this.findTimer = registry.timer("db_operation_latency_seconds", "op", "findByCode");
        this.existsTimer = registry.timer("db_operation_latency_seconds", "op", "existsByCode");
        this.saveTimer = registry.timer("db_operation_latency_seconds", "op", "save");
        this.incrementTimer = registry.timer("db_operation_latency_seconds", "op", "incrementClick");
    }

    private static final RowMapper<ShortUrl> MAPPER = new RowMapper<>() {
        @Override
        public ShortUrl mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new ShortUrl(
                    rs.getString("code"),
                    rs.getString("long_url"),
                    rs.getTimestamp("created_at").toInstant(),
                    rs.getString("created_by_key"),
                    rs.getBoolean("custom_alias"),
                    rs.getLong("click_count")
            );
        }
    };

    @Override
    public Optional<ShortUrl> findByCode(String code) {
        long start = System.nanoTime();
        try {
            return jdbcTemplate.query("SELECT * FROM short_url WHERE code = ?", MAPPER, code).stream().findFirst();
        } finally {
            findTimer.record(System.nanoTime() - start, java.util.concurrent.TimeUnit.NANOSECONDS);
        }
    }

    @Override
    public boolean existsByCode(String code) {
        long start = System.nanoTime();
        try {
            Integer i = jdbcTemplate.queryForObject("SELECT 1 FROM short_url WHERE code = ?", Integer.class, code);
            return i != null;
        } finally {
            existsTimer.record(System.nanoTime() - start, java.util.concurrent.TimeUnit.NANOSECONDS);
        }
    }

    @Override
    public ShortUrl save(ShortUrl s) {
        long start = System.nanoTime();
        try {
            jdbcTemplate.update("INSERT INTO short_url(code,long_url,created_at,created_by_key,custom_alias,click_count) VALUES (?,?,?,?,?,?)",
                    s.code(), s.longUrl(), java.sql.Timestamp.from(s.createdAt()), s.createdByKey(), s.customAlias(), s.clickCount());
            return s;
        } finally {
            saveTimer.record(System.nanoTime() - start, java.util.concurrent.TimeUnit.NANOSECONDS);
        }
    }

    @Override
    public void incrementClickCount(String code) {
        long start = System.nanoTime();
        try {
            jdbcTemplate.update("UPDATE short_url SET click_count = click_count + 1 WHERE code = ?", code);
        } finally {
            incrementTimer.record(System.nanoTime() - start, java.util.concurrent.TimeUnit.NANOSECONDS);
        }
    }
}
