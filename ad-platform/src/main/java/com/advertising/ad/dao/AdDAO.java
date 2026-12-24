
package com.advertising.ad.dao;

import com.advertising.ad.model.Ad;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AdDAO {

    private final JdbcTemplate jdbcTemplate;

    public AdDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 广告数据映射
    private final RowMapper<Ad> rowMapper = (rs, rowNum) ->
            new Ad(
                    rs.getLong("id"),
                    rs.getString("code"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getString("category"),
                    rs.getString("image_url"),
                    rs.getString("target_url"),
                    rs.getBoolean("active")
            );

    // 查询所有有效广告
    public List<Ad> findAllActive() {
        String sql = """
                SELECT * FROM ads
                WHERE active = TRUE
                ORDER BY id
                """;

        return jdbcTemplate.query(sql, rowMapper);
    }

    // 根据用户兴趣推荐广告
    public List<Ad> findRecommended(String userId, int limit) {
        String sql = """
                SELECT a.*
                FROM ads a
                LEFT JOIN user_interests u
                    ON a.category = u.category
                    AND u.user_id = ?
                WHERE a.active = TRUE
                ORDER BY COALESCE(u.score, 0) DESC, a.id
                LIMIT ?
                """;

        return jdbcTemplate.query(
                sql, rowMapper, userId, limit
        );
    }
}
