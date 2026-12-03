package com.cinematch.integration.tmdb;

import com.cinematch.config.TmdbProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class TmdbClient {

    private final WebClient webClient;

    public TmdbClient(TmdbProperties tmdbProperties) {
        this.webClient = WebClient.builder()
                .baseUrl(tmdbProperties.getBaseUrl())
                .defaultHeader("Authorization", "Bearer " + tmdbProperties.getApiKey())
                .defaultHeader("accept", "application/json")
                .build();
    }

    public Flux<TmdbMovieResponse> fetchPopularMovies(int pages) {
        return Flux.range(1, pages)
                .concatMap(page ->
                        webClient.get()
                                .uri(uriBuilder -> uriBuilder
                                        .path("/movie/popular")
                                        .queryParam("page", page)
                                        .build())
                                .retrieve()
                                .bodyToMono(TmdbPageResponse.class)
                                .flatMapMany(response -> Flux.fromIterable(response.results()))
                                .onErrorMap(WebClientResponseException.class, ex -> {
                                    log.error("TMDB API error on page {}: HTTP {}", page, ex.getStatusCode().value());
                                    return new TmdbApiException("TMDB API error: " + ex.getStatusCode().value(), ex);
                                })
                                .onErrorMap(Exception.class, ex -> {
                                    if (ex instanceof TmdbApiException) return ex;
                                    log.error("TMDB connection error: {}", ex.getMessage());
                                    return new TmdbApiException("TMDB connection error", ex);
                                })
                );
    }

    public Mono<TmdbMovieResponse> fetchMovieDetails(int tmdbId) {
        return webClient.get()
                .uri("/movie/{id}", tmdbId)
                .retrieve()
                .bodyToMono(TmdbMovieResponse.class)
                .onErrorMap(WebClientResponseException.class, ex -> {
                    log.error("TMDB API error for movie {}: HTTP {}", tmdbId, ex.getStatusCode().value());
                    return new TmdbApiException("TMDB API error: " + ex.getStatusCode().value(), ex);
                })
                .onErrorMap(Exception.class, ex -> {
                    if (ex instanceof TmdbApiException) return ex;
                    log.error("TMDB connection error for movie {}: {}", tmdbId, ex.getMessage());
                    return new TmdbApiException("TMDB connection error", ex);
                });
    }
}
