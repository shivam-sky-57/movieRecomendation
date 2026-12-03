package com.cinematch.dto.recommendation;

import com.cinematch.entity.Movie;

public record ExplainedRecommendation(
        Movie movie,
        double hybridScore,
        String explanation
) {}
