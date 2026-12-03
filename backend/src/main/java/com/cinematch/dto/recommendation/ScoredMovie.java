package com.cinematch.dto.recommendation;

import com.cinematch.entity.Movie;

public record ScoredMovie(Movie movie, double vectorScore) {}
