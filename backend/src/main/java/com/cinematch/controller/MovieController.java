package com.cinematch.controller;

import com.cinematch.dto.movie.MovieDto;
import com.cinematch.dto.movie.MovieListRequest;
import com.cinematch.dto.movie.PagedMovieResponse;
import com.cinematch.service.MovieService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    @GetMapping
    public ResponseEntity<PagedMovieResponse> getMovies(
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) Integer yearFrom,
            @RequestParam(required = false) Integer yearTo,
            @RequestParam(required = false) Integer maxRuntime,
            @RequestParam(required = false) Double minRating,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size
    ) {
        MovieListRequest request = new MovieListRequest(
                genre, language, yearFrom, yearTo, maxRuntime, minRating, page, size);
        return ResponseEntity.ok(movieService.getMovies(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieDto> getMovieById(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getMovieById(id));
    }
}
