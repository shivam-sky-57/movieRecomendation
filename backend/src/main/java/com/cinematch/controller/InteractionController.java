package com.cinematch.controller;

import com.cinematch.dto.interaction.InteractionRequest;
import com.cinematch.dto.interaction.InteractionResponse;
import com.cinematch.entity.User;
import com.cinematch.repository.UserRepository;
import com.cinematch.service.InteractionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/movies/{id}/interactions")
@RequiredArgsConstructor
public class InteractionController {

    private final InteractionService interactionService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<InteractionResponse> recordInteraction(
            @PathVariable Long id,
            @Valid @RequestBody InteractionRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        UUID userId = userRepository.findByEmail(userDetails.getUsername())
                .map(User::getId)
                .orElseThrow();

        InteractionResponse response = interactionService.record(userId, id, request);

        // 201 for new interaction, 200 for update — use 201 as default (simpler)
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
