package com.cinematch.integration.tmdb;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TmdbGenre(
        @JsonProperty("id") Integer id,
        @JsonProperty("name") String name
) {}
