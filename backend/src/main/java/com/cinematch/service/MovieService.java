package com.cinematch.service;

import com.cinematch.dto.movie.MovieDto;
import com.cinematch.dto.movie.MovieListRequest;
import com.cinematch.dto.movie.PagedMovieResponse;
import com.cinematch.exception.ResourceNotFoundException;
import com.cinematch.repository.MovieRepository;
import com.cinematch.repository.spec.MovieSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovieService {

    private final MovieRepository movieRepository;

    public PagedMovieResponse getMovies(MovieListRequest request) {
        var spec = MovieSpecification.withFilters(
                request.genre(),
                request.language(),
                request.yearFrom(),
                request.yearTo(),
                request.maxRuntime(),
                request.minRating()
        );

        PageRequest pageable = PageRequest.of(
                request.page(),
                request.size(),
                Sort.by(Sort.Direction.DESC, "voteAverage")
        );

        Page<MovieDto> page = movieRepository.findAll(spec, pageable)
                .map(MovieDto::from);

        return new PagedMovieResponse(
                page.getContent(),
                page.getNumber(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }

    public MovieDto getMovieById(Long id) {
        return movieRepository.findById(id)
                .map(MovieDto::from)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found: " + id));
    }
}
