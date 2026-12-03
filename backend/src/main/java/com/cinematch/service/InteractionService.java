package com.cinematch.service;

import com.cinematch.dto.interaction.InteractionRequest;
import com.cinematch.dto.interaction.InteractionResponse;
import com.cinematch.entity.UserInteraction;
import com.cinematch.exception.ResourceNotFoundException;
import com.cinematch.repository.MovieRepository;
import com.cinematch.repository.UserInteractionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InteractionService {

    private final UserInteractionRepository interactionRepository;
    private final MovieRepository movieRepository;

    @Transactional
    public InteractionResponse record(UUID userId, Long movieId, InteractionRequest request) {
        // Verify movie exists
        movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found: " + movieId));

        // Upsert: update if exists, insert if not
        UserInteraction interaction = interactionRepository
                .findByUserIdAndMovieIdAndAction(userId, movieId, request.action())
                .map(existing -> {
                    existing.setRating(request.rating());
                    existing.setCreatedAt(LocalDateTime.now());
                    return existing;
                })
                .orElseGet(() -> UserInteraction.builder()
                        .userId(userId)
                        .movieId(movieId)
                        .action(request.action())
                        .rating(request.rating())
                        .build());

        UserInteraction saved = interactionRepository.save(interaction);

        return new InteractionResponse(
                saved.getId(),
                saved.getUserId(),
                saved.getMovieId(),
                saved.getAction(),
                saved.getRating(),
                saved.getCreatedAt()
        );
    }
}
