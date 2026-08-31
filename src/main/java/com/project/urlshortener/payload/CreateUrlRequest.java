package com.project.urlshortener.payload;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateUrlRequest {
    @NotBlank(message = "Original URL cannot blank")
    private String originalUrl;
}
