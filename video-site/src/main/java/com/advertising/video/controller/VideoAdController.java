package com.advertising.video.controller;

import com.advertising.video.service.VideoAdService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/video-ads")
public class VideoAdController {

    private final VideoAdService videoAdService;

    public VideoAdController(VideoAdService videoAdService) {
        this.videoAdService = videoAdService;
    }

    // 获取推荐广告
    @GetMapping(
            value = "/recommend",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public String recommend(
            @RequestParam("userId") String userId
    ) {
        return videoAdService.getRecommendedAds(userId);
    }

    // 记录广告事件
    @PostMapping("/events")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void recordEvent(@RequestBody AdEventRequest event) {

        videoAdService.recordEvent(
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