package com.cinematch.controller;

import com.cinematch.dto.admin.IngestRequest;
import com.cinematch.dto.admin.IngestResponse;
import com.cinematch.service.MovieIngestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final MovieIngestionService movieIngestionService;

    @PostMapping("/movies/ingest")
    public ResponseEntity<IngestResponse> ingestMovies(
            @Valid @RequestBody(required = false) IngestRequest request) {
        if (request == null) {
            request = new IngestRequest();
        }
        IngestResponse response = movieIngestionService.ingestFromTmdb(request.pages());
        return ResponseEntity.ok(response);
    }
}
