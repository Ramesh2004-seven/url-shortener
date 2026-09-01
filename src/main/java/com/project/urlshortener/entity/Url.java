package com.project.urlshortener.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "urls",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "original_url"),
                @UniqueConstraint(columnNames = "short_code")
        }
)
@Data
@RequiredArgsConstructor
public class Url {
    @Id
    private Long id;

    @Column(nullable = false)
    private String originalUrl;

    @Column(nullable = false, unique = true)
    private String shortCode;


    private LocalDateTime expiresAt;
}
