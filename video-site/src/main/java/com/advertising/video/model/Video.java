package com.advertising.video.model;

import java.time.OffsetDateTime;

public record Video(
        long id,
        String code,
        String title,
        String category,
        String description,
        String videoUrl,
        int durationSeconds,
        OffsetDateTime publishedAt
) {
}