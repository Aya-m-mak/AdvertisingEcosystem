package com.advertising.news.controller;

import com.advertising.news.service.NewsAdService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/news-ads")
public class NewsAdController {

    private final NewsAdService newsAdService;

    public NewsAdController(NewsAdService newsAdService) {
        this.newsAdService = newsAdService;
    }

    // 获取推荐广告
    @GetMapping(
            value = "/recommend",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public String recommend(
            @RequestParam("userId") String userId
    ) {
        return newsAdService.getRecommendedAds(userId);
    }

    // 记录广告事件
    @PostMapping("/events")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void recordEvent(@RequestBody AdEventRequest event) {

        newsAdService.recordEvent(
                event.adId(),
                event.userId(),
                event.eventType()
        );
    }

    public record AdEventRequest(
            Long adId,
            String userId,
            String eventType
    ) {
    }
}