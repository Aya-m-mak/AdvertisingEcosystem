
package com.advertising.ad.service;

import com.advertising.ad.dao.AdDAO;
import com.advertising.ad.model.Ad;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdService {

    private final AdDAO adDAO;

    public AdService(AdDAO adDAO) {
        this.adDAO = adDAO;
    }

    // 获取全部有效广告
    public List<Ad> getAllAds() {
        return adDAO.findAllActive();
    }

    // 个性化广告推荐
    public List<Ad> recommend(String userId, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 20));
        return adDAO.findRecommended(userId, safeLimit);
    }
}
