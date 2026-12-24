package com.advertising.video.controller;

import com.advertising.video.model.Video;
import com.advertising.video.service.VideoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    private final VideoService videoService;

    public VideoController(VideoService videoService) {
        this.videoService = videoService;
    }

    @GetMapping
    public List<Video> findAll(
            @RequestParam(value = "category", required = false)
            String category
    ) {
        return videoService.findAll(category);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Video> findById(
            @PathVariable("id") long id
    ) {
        return videoService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }
}