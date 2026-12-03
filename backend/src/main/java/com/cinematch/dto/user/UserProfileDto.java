package com.cinematch.dto.user;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserProfileDto(
        UUID id,
        String email,
        String name,
        String role,
        LocalDateTime createdAt
) {}
