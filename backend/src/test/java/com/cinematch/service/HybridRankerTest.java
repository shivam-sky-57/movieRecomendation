package com.cinematch.service;

import com.cinematch.config.RankingConfig;
import com.cinematch.dto.recommendation.RankedCandidate;
import com.cinematch.dto.recommendation.ScoredMovie;
import com.cinematch.dto.recommendation.UserPreferenceProfile;
import com.cinematch.entity.Movie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class HybridRankerTest {

    HybridRanker ranker;

    @BeforeEach
    void setUp() {
        RankingConfig config = new RankingConfig();
        config.setVectorWeight(0.7);
        config.setPreferenceWeight(0.3);
        ranker = new HybridRanker(config);
    }

    private Movie movie(long id, List<String> genres, String language) {
        return Movie.builder().id(id).tmdbId((int) id).title("Movie " + id)
                .genres(genres).language(language).build();
    }

    @Test
    void watchedMoviesAreExcluded() {
        Movie watched = movie(1L, List.of("Drama"), "en");
        Movie notWatched = movie(2L, List.of("Drama"), "en");

        List<ScoredMovie> candidates = List.of(
                new ScoredMovie(watched, 0.9),
                new ScoredMovie(notWatched, 0.8)
        );

        UserPreferenceProfile profile = new UserPreferenceProfile(
                Set.of(1L), Set.of(), Map.of(), Map.of(), 0.0);

        List<RankedCandidate> result = ranker.rank(candidates, profile);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).movie().getId()).isEqualTo(2L);
    }

    @Test
    void dislikedMoviesAreExcluded() {
        Movie disliked = movie(1L, List.of("Horror"), "en");
        Movie normal = movie(2L, List.of("Drama"), "en");

        List<ScoredMovie> candidates = List.of(
                new ScoredMovie(disliked, 0.9),
                new ScoredMovie(normal, 0.8)
        );

        UserPreferenceProfile profile = new UserPreferenceProfile(
                Set.of(), Set.of(1L), Map.of(), Map.of(), 0.0);

        List<RankedCandidate> result = ranker.rank(candidates, profile);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).movie().getId()).isEqualTo(2L);
    }

    @Test
    void likedGenreRanksHigherThanDislikedGenre() {
        Movie likedGenreMovie = movie(1L, List.of("Drama"), "en");
        Movie dislikedGenreMovie = movie(2L, List.of("Horror"), "en");

        // Both have same vector score but different genre preferences
        List<ScoredMovie> candidates = List.of(
                new ScoredMovie(likedGenreMovie, 0.8),
                new ScoredMovie(dislikedGenreMovie, 0.8)
        );

        UserPreferenceProfile profile = new UserPreferenceProfile(
                Set.of(), Set.of(),
                Map.of("Drama", 2.0, "Horror", -2.0),
                Map.of(),
                7.0
        );

        List<RankedCandidate> result = ranker.rank(candidates, profile);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).movie().getId()).isEqualTo(1L);
        assertThat(result.get(0).hybridScore()).isGreaterThan(result.get(1).hybridScore());
    }

    @Test
    void hybridScoreComputedCorrectly() {
        Movie m = movie(1L, List.of("Drama"), "en");
        List<ScoredMovie> candidates = List.of(new ScoredMovie(m, 0.8));

        // preference score for Drama=1.0, language en=0.5 → avg = 0.75, clamped = 0.75
        // hybrid = 0.7 * 0.8 + 0.3 * 0.75 = 0.56 + 0.225 = 0.785
        UserPreferenceProfile profile = new UserPreferenceProfile(
                Set.of(), Set.of(),
                Map.of("Drama", 1.0),
                Map.of("en", 0.5),
                0.0
        );

        List<RankedCandidate> result = ranker.rank(candidates, profile);

        assertThat(result).hasSize(1);
        // preference = (1.0 + 0.5) / 2 = 0.75
        // hybrid = 0.7*0.8 + 0.3*0.75 = 0.785
        assertThat(result.get(0).hybridScore()).isCloseTo(0.785, within(0.001));
    }

    @Test
    void emptyProfileReturnsVectorScoreOnly() {
        Movie m = movie(1L, List.of("Drama"), "en");
        List<ScoredMovie> candidates = List.of(new ScoredMovie(m, 0.9));
        UserPreferenceProfile empty = UserPreferenceProfile.empty();

        List<RankedCandidate> result = ranker.rank(candidates, empty);

        // preference = 0, hybrid = 0.7*0.9 + 0.3*0 = 0.63
        assertThat(result).hasSize(1);
        assertThat(result.get(0).hybridScore()).isCloseTo(0.63, within(0.001));
    }
}
