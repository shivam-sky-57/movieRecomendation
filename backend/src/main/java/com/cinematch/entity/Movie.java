package com.cinematch.entity;

import com.cinematch.entity.converter.GenreListConverter;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "movies")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tmdb_id", nullable = false, unique = true)
    private Integer tmdbId;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String overview;

    @Convert(converter = GenreListConverter.class)
    @Column(columnDefinition = "JSONB")
    @Builder.Default
    private List<String> genres = new ArrayList<>();

    @Column(name = "release_year")
    private Integer releaseYear;

    private Integer runtime;

    @Column(length = 10)
    private String language;

    @Column(name = "vote_average", precision = 3, scale = 1)
    private BigDecimal voteAverage;

    @Column(name = "poster_url", length = 1000)
    private String posterUrl;
}
