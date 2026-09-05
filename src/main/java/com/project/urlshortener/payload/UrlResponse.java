package com.project.urlshortener.payload;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UrlResponse {
    private Long id;
    private String originalUrl;
    private String shortCode;
    private String shortUrl;
    private LocalDateTime expiresAt;
}
