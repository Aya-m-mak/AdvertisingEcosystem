package com.advertising.ad.service;

import com.advertising.ad.dao.AdEventDAO;
import com.advertising.ad.dao.InterestDAO;
import com.advertising.ad.model.AdStats;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class AdEventService {

    private final AdEventDAO adEventDAO;
    private final InterestDAO interestDAO;

    public AdEventService(
            AdEventDAO adEventDAO,
            InterestDAO interestDAO
    ) {
        this.adEventDAO = adEventDAO;
        this.interestDAO = interestDAO;
    }

    // 记录广告事件并更新用户兴趣
    @Transactional
    public boolean recordEvent(
            Long adId,
            String userId,
            String site,
            String eventType
    ) {

        if (adId == null || adId <= 0) {
            throw new IllegalArgumentException("Invalid ad ID");
        }

        if (userId == null ||
                !userId.matches("demo-[A-Za-z0-9-]{1,59}")) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        if (site == null || !Set.of(
                "ad-platform",
                "shop-service",
                "news-site",
                "video-site"
        ).contains(site)) {
            throw new IllegalArgumentException("Invalid site");
        }

        if (eventType == null || !Set.of(
                "IMPRESSION", "CLICK"
        ).contains(eventType)) {
            throw new IllegalArgumentException("Invalid event type");
        }

        boolean saved = adEventDAO.recordEvent(
                adId, userId, site, eventType
        ) == 1;

        // 点击广告后增加对应类别的兴趣分值
        if (saved && "CLICK".equals(eventType)) {
            interestDAO.increaseFromAd(userId, adId);
        }

        return saved;
    }

    // 获取广告统计
    public List<AdStats> getStats() {
        return adEventDAO.findStats();
    }
}
