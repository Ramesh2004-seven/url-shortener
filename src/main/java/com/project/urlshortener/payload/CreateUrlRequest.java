package com.project.urlshortener.payload;

import lombok.Data;

@Data
public class CreateUrlRequest {
    private String OriginalUrl;
}
