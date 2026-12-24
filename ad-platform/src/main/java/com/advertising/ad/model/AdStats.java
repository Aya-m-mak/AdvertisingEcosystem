package com.advertising.ad.model;

public record AdStats(
        long adId,
        String code,
        String title,
        long impressions,
        long clicks
) {
}
