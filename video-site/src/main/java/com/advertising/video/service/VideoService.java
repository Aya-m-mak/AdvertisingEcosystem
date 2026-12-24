package com.advertising.video.service;

import com.advertising.video.dao.VideoDAO;
import com.advertising.video.model.Video;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VideoService {

    private final VideoDAO videoDAO;

    public VideoService(VideoDAO videoDAO) {
        this.videoDAO = videoDAO;
    }

    public List<Video> findAll(String category) {
        return videoDAO.findAll(category);
    }

    public Optional<Video> findById(long id) {
        return videoDAO.findById(id);
    }
}