package com.project.urlshortener.payload;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class CreateUrlResponse {
    private String originalUrl;
    private String shortCode;
    private String shortUrl;
}
