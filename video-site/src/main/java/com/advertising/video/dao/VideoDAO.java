package com.advertising.video.dao;

import com.advertising.video.model.Video;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class VideoDAO {

    private final JdbcTemplate jdbcTemplate;

    public VideoDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Video> mapper =
            (rs, rowNum) -> new Video(
                    rs.getLong("id"),
                    rs.getString("code"),
                    rs.getString("title"),
                    rs.getString("category"),
                    rs.getString("description"),
                    rs.getString("video_url"),
                    rs.getInt("duration_seconds"),
                    rs.getObject("published_at", OffsetDateTime.class)
            );

    public List<Video> findAll(String category) {
        if (category == null || category.isBlank()) {
            return jdbcTemplate.query(
                    "SELECT * FROM videos ORDER BY id",
                    mapper
            );
        }

        return jdbcTemplate.query(
                "SELECT * FROM videos WHERE category = ? ORDER BY id",
                mapper,
                category
        );
    }

    public Optional<Video> findById(long id) {
        return jdbcTemplate.query(
                "SELECT * FROM videos WHERE id = ?",
                mapper,
                id
        ).stream().findFirst();
    }
}