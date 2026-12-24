package com.advertising.ad.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class InterestDAO {

    private final JdbcTemplate jdbcTemplate;

    public InterestDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 根据广告点击更新用户兴趣
    public int increaseFromAd(String userId, long adId) {

        String sql = """
                INSERT INTO user_interests
                    (user_id, category, score)
                SELECT ?, category, 3
                FROM ads
                WHERE id = ?
                ON CONFLICT (user_id, category)
                DO UPDATE SET
                    score = LEAST(
                        user_interests.score::bigint
                        + EXCLUDED.score, 10000
                    )::INTEGER,
                    updated_at = CURRENT_TIMESTAMP
                """;

        return jdbcTemplate.update(sql, userId, adId);
    }
}
