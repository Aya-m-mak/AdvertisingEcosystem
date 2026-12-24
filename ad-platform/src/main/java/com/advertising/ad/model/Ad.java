package com.advertising.ad.model;

public record Ad(
        long id,
        String code,
        String title,
        String description,
        String category,
        String imageUrl,
        String targetUrl,
        boolean active
) {
}
