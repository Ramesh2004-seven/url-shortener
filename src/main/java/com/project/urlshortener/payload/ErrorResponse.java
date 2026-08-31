package com.project.urlshortener.payload;

import lombok.Data;

@Data
public class ErrorResponse {
    private int status;
    private String message;
}
