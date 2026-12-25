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
        // 仅媒体站点产生演示费用；使用原子更新避免超出预算。
        java.math.BigDecimal charge = site.equals("ad-platform")
                ? java.math.BigDecimal.ZERO
                : new java.math.BigDecimal(eventType.equals("CLICK") ? "0.50" : "0.05");
        int reserved = jdbcTemplate.update("""
                UPDATE ads SET spent = spent + ?
                WHERE id = ? AND active = TRUE AND review_status = 'APPROVED'
                  AND spent + ? <= budget
                """, charge, adId, charge);
        if (reserved == 0) return 0;
        String sql = """
                INSERT INTO ad_events
                    (ad_id, user_id, site, event_type, charge)
                SELECT id, ?, ?, ?, ?
                FROM ads
                WHERE id = ? AND active = TRUE
                """;

        return jdbcTemplate.update(
                sql, userId, site, eventType, charge, adId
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
