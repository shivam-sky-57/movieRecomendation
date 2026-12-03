package com.cinematch.dto.interaction;

import com.cinematch.entity.InteractionAction;

import java.time.LocalDateTime;
import java.util.UUID;

public record InteractionResponse(
        Long id,
        UUID userId,
        Long movieId,
        InteractionAction action,
        Integer rating,
        LocalDateTime createdAt
) {}
