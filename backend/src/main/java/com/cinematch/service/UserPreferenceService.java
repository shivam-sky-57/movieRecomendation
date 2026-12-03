package com.cinematch.service;

import com.cinematch.dto.recommendation.UserPreferenceProfile;
import com.cinematch.entity.InteractionAction;
import com.cinematch.entity.Movie;
import com.cinematch.entity.UserInteraction;
import com.cinematch.repository.MovieRepository;
import com.cinematch.repository.UserInteractionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class UserPreferenceService {

    private final UserInteractionRepository interactionRepository;
    private final MovieRepository movieRepository;

    public UserPreferenceProfile buildProfile(UUID userId) {
        if (userId == null) {
            return UserPreferenceProfile.empty();
        }

        List<UserInteraction> interactions = interactionRepository.findByUserId(userId);
        if (interactions.isEmpty()) {
            return UserPreferenceProfile.empty();
        }

        Set<Long> watchedIds = new HashSet<>();
        Set<Long> dislikedIds = new HashSet<>();
        Map<String, Double> genreScores = new HashMap<>();
        Map<String, Double> languageScores = new HashMap<>();
        List<Double> ratings = new ArrayList<>();

        // Collect unique movie IDs for batch fetch
        Set<Long> movieIds = new HashSet<>();
        for (UserInteraction i : interactions) {
            movieIds.add(i.getMovieId());
        }
        Map<Long, Movie> movieMap = new HashMap<>();
        movieRepository.findAllByIdIn(new ArrayList<>(movieIds))
                .forEach(m -> movieMap.put(m.getId(), m));

        for (UserInteraction interaction : interactions) {
            Movie movie = movieMap.get(interaction.getMovieId());
            if (movie == null) continue;

            if (interaction.getAction() == InteractionAction.WATCHED) {
                watchedIds.add(interaction.getMovieId());
            }

            if (interaction.getAction() == InteractionAction.DISLIKED) {
                dislikedIds.add(interaction.getMovieId());
                applySignal(movie, genreScores, languageScores, -1.0);
            }

            boolean isPositive = interaction.getAction() == InteractionAction.LIKED
                    || (interaction.getRating() != null && interaction.getRating() >= 7);

            if (isPositive) {
                applySignal(movie, genreScores, languageScores, +1.0);
            }

            if (interaction.getRating() != null) {
                ratings.add(interaction.getRating().doubleValue());
            }
        }

        double avgRating = ratings.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);

        return new UserPreferenceProfile(
                Collections.unmodifiableSet(watchedIds),
                Collections.unmodifiableSet(dislikedIds),
                Collections.unmodifiableMap(genreScores),
                Collections.unmodifiableMap(languageScores),
                avgRating
        );
    }

    private void applySignal(Movie movie,
                              Map<String, Double> genreScores,
                              Map<String, Double> languageScores,
                              double delta) {
        if (movie.getGenres() != null) {
            for (String genre : movie.getGenres()) {
                genreScores.merge(genre, delta, Double::sum);
            }
        }
        if (movie.getLanguage() != null) {
            languageScores.merge(movie.getLanguage(), delta, Double::sum);
        }
    }
}
