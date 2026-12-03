package com.cinematch.ai;

import com.cinematch.dto.recommendation.ExplainedRecommendation;
import com.cinematch.dto.recommendation.RankedCandidate;
import com.cinematch.entity.Movie;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExplanationService {

    private static final int MAX_QUERY_LENGTH = 500;
    private static final String SYSTEM_PROMPT = """
            You are a movie recommendation assistant.
            You will be given a user's request and a list of movies retrieved from a database.
            For each movie, write exactly 2-3 sentences explaining why it matches the user's request.
            Base your explanation ONLY on the movie data provided. \
            Do NOT invent cast members, plot details, awards, or ratings not present in the data.
            Respond with a JSON array: [{"movieId": <id>, "explanation": "<text>"}]
            """;

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    public List<ExplainedRecommendation> explain(List<RankedCandidate> candidates, String userQuery) {
        if (candidates.isEmpty()) {
            return List.of();
        }

        String truncatedQuery = userQuery != null
                ? userQuery.substring(0, Math.min(userQuery.length(), MAX_QUERY_LENGTH))
                : "";

        try {
            String movieDataJson = buildMovieDataJson(candidates);
            String userMessage = "User request: " + truncatedQuery + "\n\nMovies:\n" + movieDataJson;

            String responseContent = chatClient.prompt()
                    .system(SYSTEM_PROMPT)
                    .user((String) userMessage)
                    .call()
                    .content();

            Map<Long, String> explanations = parseExplanations(responseContent);

            return candidates.stream()
                    .map(c -> new ExplainedRecommendation(
                            c.movie(),
                            c.hybridScore(),
                            explanations.get(c.movie().getId())
                    ))
                    .toList();

        } catch (Exception e) {
            log.warn("LLM explanation failed, returning candidates without explanations: {}", e.getMessage());
            return candidates.stream()
                    .map(c -> new ExplainedRecommendation(c.movie(), c.hybridScore(), null))
                    .toList();
        }
    }

    private String buildMovieDataJson(List<RankedCandidate> candidates) throws Exception {
        List<Map<String, Object>> movieData = candidates.stream()
                .map(c -> {
                    Movie m = c.movie();
                    return Map.<String, Object>of(
                            "movieId", m.getId(),
                            "title", m.getTitle() != null ? m.getTitle() : "",
                            "overview", m.getOverview() != null ? m.getOverview() : "",
                            "genres", m.getGenres() != null ? m.getGenres() : List.of(),
                            "releaseYear", m.getReleaseYear() != null ? m.getReleaseYear() : 0,
                            "voteAverage", m.getVoteAverage() != null ? m.getVoteAverage() : 0
                    );
                })
                .toList();
        return objectMapper.writeValueAsString(movieData);
    }

    private Map<Long, String> parseExplanations(String responseContent) {
        if (responseContent == null || responseContent.isBlank()) {
            return Map.of();
        }
        try {
            // Strip any <think>...</think> reasoning block and extract the JSON array
            String json = responseContent.replaceAll("(?s)<think>.*?</think>", "").trim();
            int start = json.indexOf('[');
            int end = json.lastIndexOf(']') + 1;
            if (start >= 0 && end > start) {
                json = json.substring(start, end);
            }

            List<Map<String, Object>> parsed = objectMapper.readValue(
                    json, new TypeReference<List<Map<String, Object>>>() {});

            return parsed.stream()
                    .filter(m -> m.get("movieId") != null && m.get("explanation") != null)
                    .collect(Collectors.toMap(
                            m -> Long.valueOf(m.get("movieId").toString()),
                            m -> m.get("explanation").toString(),
                            (existing, replacement) -> existing
                    ));
        } catch (Exception e) {
            log.warn("Failed to parse LLM explanation response: {}", e.getMessage());
            return Map.of();
        }
    }
}
