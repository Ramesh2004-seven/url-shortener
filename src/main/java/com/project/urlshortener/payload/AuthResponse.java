package com.project.urlshortener.payload;

import lombok.Data;

@Data
public class AuthResponse {
    private String message;

    private String token;
}
