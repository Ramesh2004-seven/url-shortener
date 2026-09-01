package com.project.urlshortener.payload;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateUrlRequest {
    @NotBlank(message = "Original URL cannot blank")
    private String originalUrl;
    @Future(message = "expiration time must be in the future")
    private LocalDateTime expiresAt;
}
