
package com.advertising.ad.dao;

import com.advertising.ad.model.Ad;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AdDAO {

    private final JdbcTemplate jdbcTemplate;

    private final String shopUrl;

    public AdDAO(JdbcTemplate jdbcTemplate, @Value("${shop.base-url:http://localhost:8081}") String shopUrl) {
        this.jdbcTemplate = jdbcTemplate;
        this.shopUrl = shopUrl;
    }

    // Preserve seeded local URLs while serving the configured deployment origin.
    private String targetUrl(String url) {
        String localShop = "http://localhost:8081";
        return url != null && url.startsWith(localShop + "/")
                ? shopUrl + url.substring(localShop.length()) : url;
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
                    targetUrl(rs.getString("target_url")),
                    rs.getBoolean("active")
            );

    // 查询所有有效广告
    public List<Ad> findAllActive() {
        String sql = """
                SELECT * FROM ads
                WHERE active = TRUE AND review_status = 'APPROVED' AND spent + 0.05 <= budget
                ORDER BY id
                """;

        return jdbcTemplate.query(sql, rowMapper);
    }

    // 根据用户兴趣推荐广告
    public List<Ad> findRecommended(String userId, int limit) {
        String sql = """
                SELECT a.*
                FROM ads a
                LEFT JOIN LATERAL (
                    SELECT product_id, category FROM product_views
                    WHERE user_id = ? ORDER BY id DESC LIMIT 1
                ) recent ON TRUE
                LEFT JOIN user_interests u
                    ON a.category = u.category
                    AND u.user_id = ?
                WHERE a.active = TRUE AND a.review_status = 'APPROVED'
                    AND a.spent + 0.05 <= a.budget
                ORDER BY COALESCE(a.product_id = recent.product_id, FALSE) DESC,
                    COALESCE(a.category = recent.category, FALSE) DESC,
                    COALESCE(u.score, 0) DESC, a.id
                LIMIT ?
                """;

        return jdbcTemplate.query(
                sql, rowMapper, userId, userId, limit
        );
    }
}
