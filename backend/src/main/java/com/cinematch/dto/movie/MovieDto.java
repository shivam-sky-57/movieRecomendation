package com.cinematch.dto.movie;

import com.cinematch.entity.Movie;

import java.math.BigDecimal;
import java.util.List;

public record MovieDto(
        Long id,
        Integer tmdbId,
        String title,
        String overview,
        List<String> genres,
        Integer releaseYear,
        Integer runtime,
        String language,
        BigDecimal voteAverage,
        String posterUrl
) {
    public static MovieDto from(Movie movie) {
        return new MovieDto(
                movie.getId(),
                movie.getTmdbId(),
                movie.getTitle(),
                movie.getOverview(),
                movie.getGenres(),
                movie.getReleaseYear(),
                movie.getRuntime(),
                movie.getLanguage(),
                movie.getVoteAverage(),
                movie.getPosterUrl()
        );
    }
}
