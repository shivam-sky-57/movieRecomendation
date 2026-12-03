package com.cinematch.dto.recommendation;

import java.util.Map;
import java.util.Set;

public record UserPreferenceProfile(
        Set<Long> watchedMovieIds,
        Set<Long> dislikedMovieIds,
        Map<String, Double> genreScores,
        Map<String, Double> languageScores,
        double avgRating
) {
    public static UserPreferenceProfile empty() {
        return new UserPreferenceProfile(
                Set.of(), Set.of(), Map.of(), Map.of(), 0.0);
    }
}
