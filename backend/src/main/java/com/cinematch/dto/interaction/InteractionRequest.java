package com.cinematch.dto.interaction;

import com.cinematch.entity.InteractionAction;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record InteractionRequest(
        @NotNull InteractionAction action,
        @Min(1) @Max(10) Integer rating
) {}
