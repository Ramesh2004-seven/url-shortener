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
                @UniqueConstraint(columnNames = {"user_id", "original_url"}),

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

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

}
