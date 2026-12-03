package com.cinematch.dto.movie;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record MovieListRequest(
        String genre,
        String language,
        Integer yearFrom,
        Integer yearTo,
        Integer maxRuntime,
        Double minRating,
        @Min(0) int page,
        @Min(1) @Max(50) int size
) {
    public MovieListRequest() {
        this(null, null, null, null, null, null, 0, 20);
    }
}
