package com.project.urlshortener.repository;

import com.project.urlshortener.entity.ClickAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClickAnalyticsRepository  extends JpaRepository<ClickAnalytics, Long> {
}
