package com.advertising.ad.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Repository
public class PlatformDAO {
    private final JdbcTemplate jdbc;
    public PlatformDAO(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public Map<String,Object> member(String username) {
        return jdbc.queryForMap("SELECT username, display_name, role, site, enabled FROM platform_members WHERE username=?", username);
    }
    public List<Map<String,Object>> members() {
        return jdbc.queryForList("SELECT username, display_name, role, site, enabled FROM platform_members ORDER BY role, username");
    }
    public int updateMember(String username, String name, boolean enabled) {
        return jdbc.update("UPDATE platform_members SET display_name=?, enabled=? WHERE username=? AND role <> 'ADMIN'", name, enabled, username);
    }
    public int createMember(String username, String hash, String name, String role, String site) {
        return jdbc.update("""
            INSERT INTO platform_members(username,password_hash,display_name,role,site)
            VALUES (?,?,?,?,?) ON CONFLICT (username) DO NOTHING
            """, username, hash, name, role, site);
    }
    public void recordView(String userId, long productId, String category, String site) {
        jdbc.update("INSERT INTO product_views(user_id,product_id,category,site) VALUES (?,?,?,?)",
                userId,productId,category,site);
        jdbc.update("""
            INSERT INTO user_interests(user_id,category,score) VALUES (?,?,5)
            ON CONFLICT(user_id,category) DO UPDATE SET
              score=LEAST(user_interests.score::bigint+5,10000)::integer,updated_at=CURRENT_TIMESTAMP
            """,userId,category);
    }
    public List<Map<String,Object>> interests(String userId) {
        return jdbc.queryForList("""
            SELECT user_id,category,score,updated_at FROM user_interests
            WHERE (?='' OR user_id=?) ORDER BY user_id,score DESC,category LIMIT 200
            """,userId,userId);
    }
    public List<Map<String,Object>> views(String userId) {
        return jdbc.queryForList("""
            SELECT user_id,product_id,category,site,created_at FROM product_views
            WHERE (?='' OR user_id=?) ORDER BY id DESC LIMIT 100
            """,userId,userId);
    }
    public void setInterest(String userId,String category,int score) {
        jdbc.update("""
            INSERT INTO user_interests(user_id,category,score) VALUES (?,?,?)
            ON CONFLICT(user_id,category) DO UPDATE SET score=EXCLUDED.score,updated_at=CURRENT_TIMESTAMP
            """,userId,category,score);
    }
    public long createCampaign(String owner,String code,long productId,String title,String description,
                               String category,String image,String target,BigDecimal budget) {
        return jdbc.queryForObject("""
            INSERT INTO ads(code,title,description,category,image_url,target_url,active,owner_username,product_id,review_status,budget)
            VALUES (?,?,?,?,?,?,FALSE,?,?,'PENDING',?) RETURNING id
            """,Long.class,code,title,description,category,image,target,owner,productId,budget);
    }
    public List<Map<String,Object>> campaigns(String owner) {
        return jdbc.queryForList("""
            SELECT a.id,a.code,a.title,a.description,a.category,a.image_url,a.target_url,a.product_id,
                a.owner_username,a.review_status,a.review_note,a.active,a.budget,a.spent,
                COUNT(e.id) FILTER (WHERE e.event_type='IMPRESSION') AS impressions,
                COUNT(e.id) FILTER (WHERE e.event_type='CLICK') AS clicks
            FROM ads a LEFT JOIN ad_events e ON e.ad_id=a.id
            WHERE (?='' OR a.owner_username=?) GROUP BY a.id ORDER BY a.id DESC
            """,owner,owner);
    }
    public int review(long id,String status,String note) {
        return jdbc.update("""
            UPDATE ads SET review_status=?, review_note=?, active=(?='APPROVED') WHERE id=?
            """,status,note,status,id);
    }
    public List<Map<String,Object>> mediaStats(String site) {
        return jdbc.queryForList("""
            SELECT e.site,a.code,a.title,
                COUNT(*) FILTER (WHERE e.event_type='IMPRESSION') AS impressions,
                COUNT(*) FILTER (WHERE e.event_type='CLICK') AS clicks,
                SUM(e.charge) AS revenue
            FROM ad_events e JOIN ads a ON a.id=e.ad_id
            WHERE e.site<>'ad-platform' AND (?='' OR e.site=?)
            GROUP BY e.site,a.id,a.code,a.title ORDER BY e.site,a.id
            """,site,site);
    }
}
