package com.project.urlshortener.payload;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ClickEvent {
    private String shortCode;
    private LocalDateTime clickedAt;
    private LocalDateTime expiresAt;
    private String ipAddress;
    private String userAgent;
}

