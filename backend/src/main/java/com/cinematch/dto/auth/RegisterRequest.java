package com.cinematch.dto.auth;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, message = "Password must be at least 8 characters")
        @Pattern(regexp = "^(?=.*[0-9])(?=.*[A-Z]).+$",
                message = "Password must contain at least one digit and one uppercase letter")
        String password,
        @NotBlank String name
) {}
