package com.advertising.ad.controller;

import com.advertising.ad.model.AdStats;
import com.advertising.ad.service.AdEventService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/ads")
public class AdEventController {

    private final AdEventService adEventService;

    public AdEventController(AdEventService adEventService) {
        this.adEventService = adEventService;
    }

    public record EventRequest(
            Long adId,
            String userId,
            String site,
            String eventType
    ) {
    }

    // 接收广告事件
    @PostMapping("/events")
    public ResponseEntity<Void> recordEvent(
            @RequestBody EventRequest request
    ) {
        boolean saved;

        try {
            saved = adEventService.recordEvent(
                    request.adId(),
                    request.userId(),
                    request.site(),
                    request.eventType()
            );
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage()
            );
        }

        if (!saved) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Ad not found"
            );
        }

        return ResponseEntity.noContent().build();
    }

    // 获取广告统计
    @GetMapping("/stats")
    public List<AdStats> getStats() {
        return adEventService.getStats();
    }
}
