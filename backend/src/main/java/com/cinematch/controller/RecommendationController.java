package com.cinematch.controller;

import com.cinematch.dto.recommendation.*;
import com.cinematch.entity.User;
import com.cinematch.repository.UserRepository;
import com.cinematch.service.RecommendationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final UserRepository userRepository;

    @PostMapping("/api/recommendations")
    public ResponseEntity<RecommendationResponse> recommend(
            @Valid @RequestBody RecommendationRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        UUID userId = resolveUserId(userDetails);
        return ResponseEntity.ok(recommendationService.recommend(request, userId));
    }

    @GetMapping("/api/movies/{id}/similar")
    public ResponseEntity<SimilarMoviesResponse> getSimilar(@PathVariable Long id) {
        return ResponseEntity.ok(recommendationService.findSimilar(id));
    }

    private UUID resolveUserId(UserDetails userDetails) {
        if (userDetails == null) return null;
        return userRepository.findByEmail(userDetails.getUsername())
                .map(User::getId)
                .orElse(null);
    }
}
