package com.cinematch.dto.recommendation;

import com.cinematch.dto.movie.MovieDto;

public record RecommendationItem(
        MovieDto movie,
        double score,
        String explanation
) {}
