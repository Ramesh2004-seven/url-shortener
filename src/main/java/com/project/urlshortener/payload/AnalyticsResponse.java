package com.project.urlshortener.payload;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class AnalyticsResponse {
    private String shortCode;
    private long totalClicks;
    private LocalDateTime lastClickedAt;
}
