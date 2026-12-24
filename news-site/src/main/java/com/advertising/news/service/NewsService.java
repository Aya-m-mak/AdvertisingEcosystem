package com.advertising.news.service;

import com.advertising.news.dao.NewsDAO;
import com.advertising.news.model.NewsArticle;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NewsService {

    private final NewsDAO newsDAO;

    public NewsService(NewsDAO newsDAO) {
        this.newsDAO = newsDAO;
    }

    public List<NewsArticle> getAllNews(String category) {
        return newsDAO.findAll(category);
    }

    public Optional<NewsArticle> getNewsById(long id) {
        return newsDAO.findById(id);
    }
}
