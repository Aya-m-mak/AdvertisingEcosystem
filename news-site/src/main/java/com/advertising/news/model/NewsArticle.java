package com.advertising.news.model;

import java.time.OffsetDateTime;

public record NewsArticle(
        long id,
        String code,
        String title,
        String category,
        String summary,
        String content,
        OffsetDateTime publishedAt
) {
}
