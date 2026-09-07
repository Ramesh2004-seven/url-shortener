package com.project.urlshortener.kafka;

import com.project.urlshortener.entity.ClickAnalytics;
import com.project.urlshortener.payload.ClickEvent;
import com.project.urlshortener.repository.ClickAnalyticsRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ClickEventConsumer {

    @Autowired
    private ClickAnalyticsRepository clickAnalyticsRepository;
    @KafkaListener(
            topics = "url-clicks",
            groupId = "analytics-group"
    )
    public void consume(ClickEvent clickEvent){
        ClickAnalytics analytics = new ClickAnalytics();

        analytics.setShortCode(clickEvent.getShortCode());
        analytics.setClickedAt(clickEvent.getClickedAt());
        analytics.setIpAddress(clickEvent.getIpAddress());
        analytics.setUserAgent(clickEvent.getUserAgent());

        clickAnalyticsRepository.save(analytics);
    }
}
