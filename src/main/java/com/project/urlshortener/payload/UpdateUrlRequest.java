package com.project.urlshortener.payload;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class UpdateUrlRequest {
    @NotBlank(message = "Original URL cannot be empty")
    private String originalUrl;

    @Future(message = "expiration time must be in the future")
    private LocalDateTime expiresAt;
}
