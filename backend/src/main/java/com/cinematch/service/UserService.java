package com.cinematch.service;

import com.cinematch.dto.movie.MovieDto;
import com.cinematch.dto.movie.PagedMovieResponse;
import com.cinematch.dto.user.UserProfileDto;
import com.cinematch.entity.InteractionAction;
import com.cinematch.entity.UserInteraction;
import com.cinematch.exception.ResourceNotFoundException;
import com.cinematch.repository.MovieRepository;
import com.cinematch.repository.UserInteractionRepository;
import com.cinematch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserInteractionRepository interactionRepository;
    private final MovieRepository movieRepository;

    public UserProfileDto getCurrentUser(UUID userId) {
        return userRepository.findById(userId)
                .map(u -> new UserProfileDto(u.getId(), u.getEmail(), u.getName(),
                        u.getRole().name(), u.getCreatedAt()))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public PagedMovieResponse getWatchHistory(UUID userId, Pageable pageable) {
        return getMoviesForAction(userId, InteractionAction.WATCHED, pageable);
    }

    public PagedMovieResponse getWatchlist(UUID userId, Pageable pageable) {
        return getMoviesForAction(userId, InteractionAction.ADDED_TO_WATCHLIST, pageable);
    }

    private PagedMovieResponse getMoviesForAction(UUID userId, InteractionAction action, Pageable pageable) {
        Page<UserInteraction> interactions = interactionRepository
                .findByUserIdAndActionOrderByCreatedAtDesc(userId, action, pageable);

        List<Long> movieIds = interactions.stream()
                .map(UserInteraction::getMovieId)
                .toList();

        List<MovieDto> movies = movieRepository.findAllByIdIn(movieIds).stream()
                .map(MovieDto::from)
                .toList();

        // Preserve interaction ordering
        List<MovieDto> ordered = movieIds.stream()
                .flatMap(id -> movies.stream().filter(m -> m.id().equals(id)))
                .toList();

        Page<MovieDto> page = new PageImpl<>(ordered, pageable, interactions.getTotalElements());

        return new PagedMovieResponse(
                page.getContent(),
                page.getNumber(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }
}
