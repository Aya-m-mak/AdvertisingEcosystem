package com.advertising.ad.dao;

import com.advertising.ad.model.AdStats;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AdEventDAO {

    private final JdbcTemplate jdbcTemplate;

    public AdEventDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 记录广告展示和点击
    public int recordEvent(
            long adId,
            String userId,
            String site,
            String eventType
    ) {
        String sql = """
                INSERT INTO ad_events
                    (ad_id, user_id, site, event_type)
                SELECT id, ?, ?, ?
                FROM ads
                WHERE id = ? AND active = TRUE
                """;

        return jdbcTemplate.update(
                sql, userId, site, eventType, adId
        );
    }

    // 查询广告统计数据
    public List<AdStats> findStats() {
        String sql = """
                SELECT a.id, a.code, a.title,
                       COUNT(e.id) FILTER (
                           WHERE e.event_type = 'IMPRESSION'
                       ) AS impressions,
                       COUNT(e.id) FILTER (
                           WHERE e.event_type = 'CLICK'
                       ) AS clicks
                FROM ads a
                LEFT JOIN ad_events e ON a.id = e.ad_id
                GROUP BY a.id, a.code, a.title
                ORDER BY a.id
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new AdStats(
                        rs.getLong("id"),
                        rs.getString("code"),
                        rs.getString("title"),
                        rs.getLong("impressions"),
                        rs.getLong("clicks")
                )
        );
    }
}
