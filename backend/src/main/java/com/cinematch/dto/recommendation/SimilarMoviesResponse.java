package com.cinematch.dto.recommendation;

import com.cinematch.dto.movie.MovieDto;

import java.util.List;

public record SimilarMoviesResponse(List<MovieDto> movies) {}
