package com.project.urlshortener.repository;

import com.project.urlshortener.entity.ClickAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface ClickAnalyticsRepository  extends JpaRepository<ClickAnalytics, Long> {

    long countByShortCode(String shortCode);


    Optional<ClickAnalytics> findTopByShortCodeOrderByClickedAtDesc(String shortCode);
}
