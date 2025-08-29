package com.example.urlshortener.service;

import com.example.urlshortener.domain.ShortUrl;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Optional;

@Repository
public class JdbcShortUrlRepository implements ShortUrlRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcShortUrlRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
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
        return jdbcTemplate.query("SELECT * FROM short_url WHERE code = ?", MAPPER, code).stream().findFirst();
    }

    @Override
    public boolean existsByCode(String code) {
        Integer i = jdbcTemplate.queryForObject("SELECT 1 FROM short_url WHERE code = ?", Integer.class, code);
        return i != null;
    }

    @Override
    public ShortUrl save(ShortUrl s) {
        jdbcTemplate.update("INSERT INTO short_url(code,long_url,created_at,created_by_key,custom_alias,click_count) VALUES (?,?,?,?,?,?)",
                s.code(), s.longUrl(), java.sql.Timestamp.from(s.createdAt()), s.createdByKey(), s.customAlias(), s.clickCount());
        return s;
    }

    @Override
    public void incrementClickCount(String code) {
        jdbcTemplate.update("UPDATE short_url SET click_count = click_count + 1 WHERE code = ?", code);
    }
}
