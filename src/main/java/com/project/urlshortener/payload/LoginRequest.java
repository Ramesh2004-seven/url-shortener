package com.project.urlshortener.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "username cannot not be empty")
    private String username;

    @NotBlank(message = "password cannot be empty")
    private String password;
}
