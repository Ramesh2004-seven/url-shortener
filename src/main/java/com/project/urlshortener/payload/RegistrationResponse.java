package com.project.urlshortener.payload;

import lombok.Data;

@Data
public class RegistrationResponse {
    private String message;
    private int status;
}
