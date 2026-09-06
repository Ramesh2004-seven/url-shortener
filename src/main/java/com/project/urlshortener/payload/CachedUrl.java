package com.project.urlshortener.payload;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CachedUrl {
    private String shortCode;
    private String originalUrl;
    private LocalDateTime expiresAt;
}
