package com.cinematch.service;

import com.cinematch.ai.EmbeddingService;
import com.cinematch.dto.admin.IngestResponse;
import com.cinematch.entity.Movie;
import com.cinematch.exception.ExternalServiceException;
import com.cinematch.integration.tmdb.TmdbApiException;
import com.cinematch.integration.tmdb.TmdbClient;
import com.cinematch.integration.tmdb.TmdbMovieResponse;
import com.cinematch.repository.MovieRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
@Slf4j
public class MovieIngestionService {

    private static final Map<Integer, String> TMDB_GENRE_MAP = Map.ofEntries(
            Map.entry(28, "Action"),
            Map.entry(12, "Adventure"),
            Map.entry(16, "Animation"),
            Map.entry(35, "Comedy"),
            Map.entry(80, "Crime"),
            Map.entry(99, "Documentary"),
            Map.entry(18, "Drama"),
            Map.entry(10751, "Family"),
            Map.entry(14, "Fantasy"),
            Map.entry(36, "History"),
            Map.entry(27, "Horror"),
            Map.entry(10402, "Music"),
            Map.entry(9648, "Mystery"),
            Map.entry(10749, "Romance"),
            Map.entry(878, "Science Fiction"),
            Map.entry(10770, "TV Movie"),
            Map.entry(53, "Thriller"),
            Map.entry(10752, "War"),
            Map.entry(37, "Western")
    );

    private final TmdbClient tmdbClient;
    private final MovieRepository movieRepository;
    private final ObjectMapper objectMapper;
    private final EmbeddingService embeddingService;

    @Transactional
    public IngestResponse ingestFromTmdb(int pages) {
        List<TmdbMovieResponse> movies;
        try {
            movies = tmdbClient.fetchPopularMovies(pages).collectList().block();
        } catch (TmdbApiException e) {
            log.error("TMDB ingestion failed: {}", e.getMessage());
            throw new ExternalServiceException("Failed to fetch movies from TMDB", e);
        }

        if (movies == null) {
            throw new ExternalServiceException("TMDB returned null response");
        }

        AtomicInteger processed = new AtomicInteger(0);
        AtomicInteger upserted = new AtomicInteger(0);
        List<String> errors = new ArrayList<>();

        for (TmdbMovieResponse tmdbMovie : movies) {
            processed.incrementAndGet();
            try {
                List<String> genreNames = extractGenreNames(tmdbMovie);
                String genresJson = objectMapper.writeValueAsString(genreNames);

                movieRepository.upsertMovie(
                        tmdbMovie.id(),
                        tmdbMovie.title(),
                        tmdbMovie.overview(),
                        genresJson,
                        tmdbMovie.releaseYear(),
                        tmdbMovie.runtime(),
                        tmdbMovie.originalLanguage(),
                        tmdbMovie.voteAverage(),
                        tmdbMovie.posterUrl()
                );
                upserted.incrementAndGet();

                // Generate and store embedding (non-blocking on failure)
                try {
                    Movie savedMovie = movieRepository.findByTmdbId(tmdbMovie.id()).orElse(null);
                    if (savedMovie != null) {
                        embeddingService.generateAndStore(savedMovie);
                    }
                } catch (Exception embeddingEx) {
                    String embeddingError = "Embedding failed for tmdbId=" + tmdbMovie.id() + ": " + embeddingEx.getMessage();
                    log.warn(embeddingError);
                    errors.add(embeddingError);
                }
            } catch (Exception e) {
                String error = "Failed to upsert movie tmdbId=" + tmdbMovie.id() + ": " + e.getMessage();
                log.warn(error);
                errors.add(error);
            }
        }

        return new IngestResponse(processed.get(), upserted.get(), errors);
    }

    private List<String> extractGenreNames(TmdbMovieResponse movie) {
        if (movie.genres() != null && !movie.genres().isEmpty()) {
            return movie.genres().stream().map(g -> g.name()).toList();
        }
        if (movie.genreIds() != null && !movie.genreIds().isEmpty()) {
            return movie.genreIds().stream()
                    .map(TMDB_GENRE_MAP::get)
                    .filter(java.util.Objects::nonNull)
                    .toList();
        }
        return List.of();
    }

    public Movie findOrThrow(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new com.cinematch.exception.ResourceNotFoundException("Movie not found: " + id));
    }
}
