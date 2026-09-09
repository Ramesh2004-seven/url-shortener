package com.project.urlshortener.controller;

import com.project.urlshortener.payload.AnalyticsResponse;
import com.project.urlshortener.service.AnalyticsService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.AccessDeniedException;

@RestController
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/api/analytics/{shortCode}")
    public ResponseEntity<AnalyticsResponse> getAnalytics(@PathVariable String shortCode) throws AccessDeniedException {
       AnalyticsResponse analyticsResponse = analyticsService.getAnalytics(shortCode);
       return ResponseEntity.ok(analyticsResponse);
    }
}
