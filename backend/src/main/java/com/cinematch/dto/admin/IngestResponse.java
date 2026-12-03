package com.cinematch.dto.admin;

import java.util.List;

public record IngestResponse(
        int moviesProcessed,
        int moviesUpserted,
        List<String> errors
) {}
