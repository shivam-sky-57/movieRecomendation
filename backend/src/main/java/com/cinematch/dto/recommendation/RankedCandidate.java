package com.cinematch.dto.recommendation;

import com.cinematch.entity.Movie;

public record RankedCandidate(
        Movie movie,
        double vectorScore,
        double preferenceScore,
        double hybridScore
) {}
