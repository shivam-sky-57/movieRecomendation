package com.cinematch.service;

import com.cinematch.ai.EmbeddingService;
import com.cinematch.ai.ExplanationService;
import com.cinematch.dto.movie.MovieDto;
import com.cinematch.dto.recommendation.*;
import com.cinematch.entity.Movie;
import com.cinematch.entity.Recommendation;
import com.cinematch.exception.ResourceNotFoundException;
import com.cinematch.repository.MovieRepository;
import com.cinematch.repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    private static final int CANDIDATE_POOL = 50;

    private final EmbeddingService embeddingService;
    private final MovieRepository movieRepository;
    private final UserPreferenceService userPreferenceService;
    private final HybridRanker hybridRanker;
    private final ExplanationService explanationService;
    private final RecommendationRepository recommendationRepository;

    @Transactional
    public RecommendationResponse recommend(RecommendationRequest request, UUID userId) {
        // Step 1: Vector search for top-50 candidates
        List<Document> documents = embeddingService.searchSimilar(request.query(), CANDIDATE_POOL);

        if (documents.isEmpty()) {
            return new RecommendationResponse(List.of(),
                    "No movies matched your request. Try broadening your filters.");
        }

        // Step 2: Resolve document IDs to Movie entities
        Map<Long, Double> vectorScoreMap = new LinkedHashMap<>();
        for (Document doc : documents) {
            Long movieId = extractMovieId(doc);
            if (movieId != null) {
                double score = doc.getScore() != null ? doc.getScore() : 0.0;
                vectorScoreMap.put(movieId, score);
            }
        }

        List<Movie> movies = movieRepository.findAllByIdIn(new ArrayList<>(vectorScoreMap.keySet()));

        // Step 3: Apply filters
        List<Movie> filtered = movies.stream()
                .filter(m -> passesFilters(m, request))
                .toList();

        if (filtered.isEmpty()) {
            return new RecommendationResponse(List.of(),
                    "No movies matched your request. Try broadening your filters.");
        }

        // Step 4: Build user preference profile
        UserPreferenceProfile profile = userPreferenceService.buildProfile(userId);

        // Step 5: Create scored candidates
        List<ScoredMovie> candidates = filtered.stream()
                .map(m -> new ScoredMovie(m, vectorScoreMap.getOrDefault(m.getId(), 0.0)))
                .toList();

        // Step 6: Hybrid rank (applies exclusions internally)
        List<RankedCandidate> ranked = hybridRanker.rank(candidates, profile);

        if (ranked.isEmpty()) {
            return new RecommendationResponse(List.of(),
                    "No movies matched your request. Try broadening your filters.");
        }

        // Step 7: Take top-N
        List<RankedCandidate> topCandidates = ranked.stream()
                .limit(request.topN())
                .toList();

        // Step 8: Generate LLM explanations
        List<ExplainedRecommendation> explained = explanationService.explain(topCandidates, request.query());

        // Step 9: Persist recommendations
        persistRecommendations(explained, userId, request.query());

        // Step 10: Build response
        List<RecommendationItem> items = explained.stream()
                .map(er -> new RecommendationItem(
                        MovieDto.from(er.movie()),
                        er.hybridScore(),
                        er.explanation()
                ))
                .toList();

        return new RecommendationResponse(items, null);
    }

    public SimilarMoviesResponse findSimilar(Long movieId) {
        // Verify movie exists
        movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found: " + movieId));

        List<Document> documents = embeddingService.searchSimilarToMovie(movieId, 11);

        List<Long> movieIds = documents.stream()
                .map(this::extractMovieId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        Map<Long, Movie> movieById = movieRepository.findAllByIdIn(movieIds).stream()
                .collect(Collectors.toMap(Movie::getId, m -> m));

        List<MovieDto> similar = movieIds.stream()
                .map(movieById::get)
                .filter(Objects::nonNull)
                .map(MovieDto::from)
                .limit(10)
                .toList();

        return new SimilarMoviesResponse(similar);
    }

    private Long extractMovieId(Document doc) {
        Object metaId = doc.getMetadata().get("movieId");
        if (metaId != null) {
            try {
                return Long.parseLong(metaId.toString());
            } catch (NumberFormatException e) {
                log.warn("Invalid movieId in document metadata: {}", metaId);
            }
        }
        String docId = doc.getId();
        if (docId != null) {
            String stripped = docId.startsWith("doc:") ? docId.substring(4) : docId;
            if (stripped.startsWith("movie-")) {
                stripped = stripped.substring(6);
            }
            try {
                return Long.parseLong(stripped);
            } catch (NumberFormatException e) {
                log.warn("Invalid movieId in document id: {}", docId);
            }
        }
        return null;
    }

    private boolean passesFilters(Movie movie, RecommendationRequest request) {
        if (request.genre() != null && !request.genre().isBlank()) {
            if (movie.getGenres() == null || !movie.getGenres().contains(request.genre())) return false;
        }
        if (request.language() != null && !request.language().isBlank()) {
            if (!request.language().equals(movie.getLanguage())) return false;
        }
        if (request.yearFrom() != null) {
            if (movie.getReleaseYear() == null || movie.getReleaseYear() < request.yearFrom()) return false;
        }
        if (request.yearTo() != null) {
            if (movie.getReleaseYear() == null || movie.getReleaseYear() > request.yearTo()) return false;
        }
        if (request.maxRuntime() != null) {
            if (movie.getRuntime() == null || movie.getRuntime() > request.maxRuntime()) return false;
        }
        if (request.minRating() != null) {
            if (movie.getVoteAverage() == null ||
                    movie.getVoteAverage().compareTo(BigDecimal.valueOf(request.minRating())) < 0) return false;
        }
        return true;
    }

    private void persistRecommendations(List<ExplainedRecommendation> recommendations,
                                         UUID userId, String queryText) {
        List<Recommendation> toSave = recommendations.stream()
                .map(er -> Recommendation.builder()
                        .userId(userId)
                        .movieId(er.movie().getId())
                        .queryText(queryText)
                        .score(BigDecimal.valueOf(er.hybridScore()).setScale(4, RoundingMode.HALF_UP))
                        .reason(er.explanation())
                        .build())
                .toList();
        recommendationRepository.saveAll(toSave);
    }
}
