package com.cinematch.integration.tmdb;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TmdbMovieResponse(
        @JsonProperty("id") Integer id,
        @JsonProperty("title") String title,
        @JsonProperty("overview") String overview,
        @JsonProperty("genres") List<TmdbGenre> genres,
        @JsonProperty("genre_ids") List<Integer> genreIds,
        @JsonProperty("release_date") String releaseDate,
        @JsonProperty("runtime") Integer runtime,
        @JsonProperty("original_language") String originalLanguage,
        @JsonProperty("vote_average") BigDecimal voteAverage,
        @JsonProperty("poster_path") String posterPath
) {
    public Integer releaseYear() {
        if (releaseDate == null || releaseDate.isBlank() || releaseDate.length() < 4) return null;
        try { return Integer.parseInt(releaseDate.substring(0, 4)); }
        catch (NumberFormatException e) { return null; }
    }

    public String posterUrl() {
        if (posterPath == null) return null;
        return "https://image.tmdb.org/t/p/w500" + posterPath;
    }
}
