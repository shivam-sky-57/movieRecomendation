package com.cinematch.dto.recommendation;

import jakarta.validation.constraints.*;

public record RecommendationRequest(
        @NotBlank @Size(max = 500) String query,
        String genre,
        String language,
        Integer yearFrom,
        Integer yearTo,
        Integer maxRuntime,
        Double minRating,
        @Min(5) @Max(10) int topN
) {
    public RecommendationRequest(String query) {
        this(query, null, null, null, null, null, null, 10);
    }
}
