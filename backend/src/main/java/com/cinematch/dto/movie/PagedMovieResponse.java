package com.cinematch.dto.movie;

import java.util.List;

public record PagedMovieResponse(
        List<MovieDto> content,
        int currentPage,
        int totalPages,
        long totalElements
) {}
