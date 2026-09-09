package com.project.urlshortener.service;

import com.project.urlshortener.entity.ClickAnalytics;
import com.project.urlshortener.entity.Url;
import com.project.urlshortener.payload.AnalyticsResponse;
import com.project.urlshortener.repository.ClickAnalyticsRepository;
import com.project.urlshortener.repository.UrlRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AnalyticsService {

    private final ClickAnalyticsRepository clickAnalyticsRepository;
     @Autowired
    private UrlRepository urlRepository;

    public AnalyticsService(ClickAnalyticsRepository clickAnalyticsRepository) {
        this.clickAnalyticsRepository = clickAnalyticsRepository;
    }

    public long getTotalClicks(String shortCode){
        return clickAnalyticsRepository.countByShortCode(shortCode);
    }

    public LocalDateTime getLastClickedAt(String shortCode){
        Optional<ClickAnalytics> clickAnalytics = clickAnalyticsRepository.findTopByShortCodeOrderByClickedAtDesc(shortCode);
        if(clickAnalytics.isPresent()){
            return clickAnalytics.get().getClickedAt();
        }
        return null;
    }

    public AnalyticsResponse getAnalytics(String shortCode) throws AccessDeniedException {
        String currentUserName = SecurityContextHolder.getContext().getAuthentication().getName();

        Optional<Url> url = urlRepository.findByShortCode(shortCode);

        String username = url.get().getUser().getUsername();

        if(!currentUserName.equals(username)){
            throw new AccessDeniedException("You dont have permission to view this analytics");
        }

        AnalyticsResponse analyticsResponse = new AnalyticsResponse();

        analyticsResponse.setLastClickedAt(getLastClickedAt(shortCode));
        analyticsResponse.setShortCode(shortCode);
        analyticsResponse.setTotalClicks(getTotalClicks(shortCode));
        return analyticsResponse;
    }


}
