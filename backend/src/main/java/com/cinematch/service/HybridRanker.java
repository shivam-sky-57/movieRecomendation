package com.cinematch.service;

import com.cinematch.config.RankingConfig;
import com.cinematch.dto.recommendation.RankedCandidate;
import com.cinematch.dto.recommendation.ScoredMovie;
import com.cinematch.dto.recommendation.UserPreferenceProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HybridRanker {

    private final RankingConfig rankingConfig;

    public List<RankedCandidate> rank(List<ScoredMovie> candidates, UserPreferenceProfile profile) {
        return candidates.stream()
                .filter(sm -> !profile.watchedMovieIds().contains(sm.movie().getId()))
                .filter(sm -> !profile.dislikedMovieIds().contains(sm.movie().getId()))
                .map(sm -> {
                    double preferenceScore = computePreferenceScore(sm, profile);
                    double clampedPreference = clamp(preferenceScore, -1.0, 1.0);
                    double hybridScore = rankingConfig.getVectorWeight() * sm.vectorScore()
                            + rankingConfig.getPreferenceWeight() * clampedPreference;
                    return new RankedCandidate(sm.movie(), sm.vectorScore(), clampedPreference, hybridScore);
                })
                .sorted(Comparator.comparingDouble(RankedCandidate::hybridScore).reversed())
                .toList();
    }

    private double computePreferenceScore(ScoredMovie sm, UserPreferenceProfile profile) {
        if (profile.genreScores().isEmpty() && profile.languageScores().isEmpty()) {
            return 0.0;
        }

        double score = 0.0;
        int signals = 0;

        if (sm.movie().getGenres() != null) {
            for (String genre : sm.movie().getGenres()) {
                Double genreScore = profile.genreScores().get(genre);
                if (genreScore != null) {
                    score += genreScore;
                    signals++;
                }
            }
        }

        if (sm.movie().getLanguage() != null) {
            Double langScore = profile.languageScores().get(sm.movie().getLanguage());
            if (langScore != null) {
                score += langScore;
                signals++;
            }
        }

        // Normalize by number of signals to keep in a reasonable range
        return signals > 0 ? score / signals : 0.0;
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
