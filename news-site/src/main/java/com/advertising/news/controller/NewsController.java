package com.advertising.news.controller;

import com.advertising.news.model.NewsArticle;
import com.advertising.news.service.NewsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final NewsService newsService;

    public NewsController(NewsService newsService) {
        this.newsService = newsService;
    }

    @GetMapping
    public List<NewsArticle> getAllNews(
            @RequestParam(name = "category", required = false)
            String category
    ) {
        return newsService.getAllNews(category);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NewsArticle> getNewsById(
            @PathVariable("id") long id
    ) {
        return newsService.getNewsById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
