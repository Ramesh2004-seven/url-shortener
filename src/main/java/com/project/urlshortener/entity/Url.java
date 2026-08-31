package com.project.urlshortener.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "urls",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "original_url"),
                @UniqueConstraint(columnNames = "short_code")
        }
)
public class Url {
    @Id
    private Long id;

    @Column(nullable = false)
    private String originalUrl;

    @Column(nullable = false, unique = true)
    private String shortCode;

    public Long getId() {
        return id;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getShortCode() {
        return shortCode;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }
}
