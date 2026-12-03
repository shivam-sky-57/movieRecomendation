package com.cinematch.dto.recommendation;

import java.util.List;

public record RecommendationResponse(
        List<RecommendationItem> items,
        String message
) {}
