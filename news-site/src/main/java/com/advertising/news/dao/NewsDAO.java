package com.advertising.news.dao;

import com.advertising.news.model.NewsArticle;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class NewsDAO {

    private final JdbcTemplate jdbcTemplate;

    public NewsDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<NewsArticle> rowMapper =
            (rs, rowNum) -> new NewsArticle(
                    rs.getLong("id"),
                    rs.getString("code"),
                    rs.getString("title"),
                    rs.getString("category"),
                    rs.getString("summary"),
                    rs.getString("content"),
                    rs.getObject("published_at", OffsetDateTime.class)
            );

    // 查询全部新闻或分类新闻
    public List<NewsArticle> findAll(String category) {
        if (category == null || category.isBlank()) {
            return jdbcTemplate.query(
                    "SELECT * FROM news_articles ORDER BY id",
                    rowMapper
            );
        }

        return jdbcTemplate.query(
                "SELECT * FROM news_articles WHERE category = ? ORDER BY id",
                rowMapper, category
        );
    }

    // 根据ID查询新闻
    public Optional<NewsArticle> findById(long id) {
        return jdbcTemplate.query(
                "SELECT * FROM news_articles WHERE id = ?",
                rowMapper, id
        ).stream().findFirst();
    }
}
