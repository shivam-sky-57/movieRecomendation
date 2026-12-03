package com.cinematch.dto.admin;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record IngestRequest(
        @Min(1) @Max(20) int pages
) {
    public IngestRequest() { this(5); }
}
