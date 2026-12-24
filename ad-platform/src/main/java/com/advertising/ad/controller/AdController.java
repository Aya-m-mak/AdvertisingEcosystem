package com.advertising.ad.controller;

import com.advertising.ad.model.Ad;
import com.advertising.ad.service.AdService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/ads")
public class AdController {

    private final AdService adService;

    public AdController(AdService adService) {
        this.adService = adService;
    }

    // 获取广告列表
    @GetMapping
    public List<Ad> getAllAds() {
        return adService.getAllAds();
    }

    // 获取个性化推荐广告
    @GetMapping("/recommend")
    public List<Ad> recommend(
            @RequestParam("userId") String userId,
            @RequestParam(name = "limit", defaultValue = "2")
            int limit
    ) {
        if (!userId.matches("demo-[A-Za-z0-9-]{1,59}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid demo user ID"
            );
        }

        return adService.recommend(userId, limit);
    }
}
