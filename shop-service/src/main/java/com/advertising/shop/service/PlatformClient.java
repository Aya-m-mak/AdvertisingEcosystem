package com.advertising.shop.service;

import com.advertising.shop.model.Product;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;

@Service
public class PlatformClient {
    private final RestClient client;
    public PlatformClient(@Value("${ad.platform.base-url:http://localhost:8082}") String baseUrl,
                          @Value("${ECOSYSTEM_SHOP_PASSWORD:}") String password){
        var factory=new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3)).build());
        factory.setReadTimeout(Duration.ofSeconds(5));
        client=RestClient.builder().baseUrl(baseUrl).requestFactory(factory)
                .defaultHeader(HttpHeaders.AUTHORIZATION,"Basic "+Base64.getEncoder()
                        .encodeToString(("shop-demo:"+password).getBytes(StandardCharsets.UTF_8))).build();
    }
    public void reportView(String userId,Product product){
        if(userId==null || !userId.matches("demo-[A-Za-z0-9-]{1,59}"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid demo user ID");
        try {
            client.post().uri("/api/integration/views")
                    .body(Map.of("userId",userId,"productId",product.getId(),"category",product.getCategory()))
                    .retrieve().toBodilessEntity();
        } catch(RestClientException e){throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Cannot report view to ad platform");}
    }
    public Map<?,?> submit(Product product,String title,String description,String imageUrl,BigDecimal budget){
        try{
            return client.post().uri("/api/integration/campaigns")
                .body(new Campaign(product.getId(),title,description,product.getCategory(),imageUrl,budget))
                .retrieve().body(Map.class);
        }catch(RestClientException e){throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Ad submission failed; check budget and platform membership");}
    }
    public record Campaign(Long productId,String title,String description,String category,String imageUrl,BigDecimal budget){}
}
