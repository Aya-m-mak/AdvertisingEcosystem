package com.advertising.video.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;
import java.time.Duration;

@Service
public class VideoAdService {

    private final String baseUrl;
    private final String authorization;

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    public VideoAdService(
            @Value("${ad.platform.base-url}") String baseUrl,
            @Value("${ECOSYSTEM_VIDEO_PASSWORD:}") String password
    ) {
        this.baseUrl = baseUrl;
        this.authorization = "Basic " + java.util.Base64.getEncoder().encodeToString(
                ("video-demo:" + password).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    // 获取个性化推荐广告
    public String getRecommendedAds(String userId) {

        if (userId == null ||
                !userId.matches("demo-[A-Za-z0-9-]{1,59}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid user ID"
            );
        }

        String url = baseUrl
                + "/api/integration/recommend?userId="
                + userId + "&limit=2";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .header("Authorization", authorization)
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY
                );
            }

            return response.body();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE
            );

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        }
    }
    // 记录广告展示和点击事件
    public void recordEvent(
            Long adId,
            String userId,
            String eventType
    ) {
        if (adId == null || adId <= 0 ||
                userId == null ||
                !userId.matches("demo-[A-Za-z0-9-]{1,59}") ||
                !("IMPRESSION".equals(eventType) ||
                        "CLICK".equals(eventType))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST
            );
        }

        String json = """
            {
              "adId": %d,
              "userId": "%s",
              "eventType": "%s"
            }
            """.formatted(adId, userId, eventType);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/integration/events"))
                .timeout(Duration.ofSeconds(5))
                .header("Authorization", authorization)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        try {
            HttpResponse<Void> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.discarding()
            );

            if (response.statusCode() != 204) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY
                );
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE
            );

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        }
    }
}