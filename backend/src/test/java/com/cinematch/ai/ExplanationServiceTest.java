package com.cinematch.ai;

import com.cinematch.dto.recommendation.ExplainedRecommendation;
import com.cinematch.dto.recommendation.RankedCandidate;
import com.cinematch.entity.Movie;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExplanationServiceTest {

    @Mock ChatClient chatClient;
    @Mock ChatClient.ChatClientRequestSpec requestSpec;
    @Mock ChatClient.ChatClientRequestSpec systemSpec;
    @Mock ChatClient.ChatClientRequestSpec userSpec;
    @Mock ChatClient.CallResponseSpec callSpec;

    ExplanationService explanationService;

    @BeforeEach
    void setUp() {
        explanationService = new ExplanationService(chatClient, new ObjectMapper());
    }

    private RankedCandidate candidate(long id) {
        Movie movie = Movie.builder()
                .id(id).tmdbId((int) id).title("Movie " + id)
                .overview("Overview " + id).genres(List.of("Drama")).releaseYear(2020)
                .build();
        return new RankedCandidate(movie, 0.8, 0.5, 0.75);
    }

    /** Wire up the mock chain and capture what's passed to system() and user(String). */
    private ArgumentCaptor<String> wireChain(String llmResponse) {
        ArgumentCaptor<String> systemCaptor = ArgumentCaptor.forClass(String.class);
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(systemCaptor.capture())).thenReturn(systemSpec);
        // user(String) overload — cast to String to disambiguate
        when(systemSpec.user(anyString())).thenReturn(userSpec);
        when(userSpec.call()).thenReturn(callSpec);
        when(callSpec.content()).thenReturn(llmResponse);
        return systemCaptor;
    }

    @Test
    void returnsExplanationsFromLlm() {
        wireChain("[{\"movieId\":1,\"explanation\":\"This is a great drama.\"}]");
        List<ExplainedRecommendation> result =
                explanationService.explain(List.of(candidate(1L)), "drama movies");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).explanation()).contains("drama");
    }

    @Test
    void queryIsTruncatedTo500Chars() {
        String longQuery = "a".repeat(1000);
        ArgumentCaptor<String> userCaptor = ArgumentCaptor.forClass(String.class);

        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(anyString())).thenReturn(systemSpec);
        when(systemSpec.user(userCaptor.capture())).thenReturn(userSpec);
        when(userSpec.call()).thenReturn(callSpec);
        when(callSpec.content()).thenReturn("[{\"movieId\":1,\"explanation\":\"Match.\"}]");

        explanationService.explain(List.of(candidate(1L)), longQuery);

        String userMessage = userCaptor.getValue();
        // Extract the query portion (between "User request: " and "\n\nMovies:")
        String prefix = "User request: ";
        int queryStart = userMessage.indexOf(prefix) + prefix.length();
        int queryEnd = userMessage.indexOf("\n\nMovies:");
        if (queryEnd > queryStart) {
            String extracted = userMessage.substring(queryStart, queryEnd);
            assertThat(extracted.length()).isLessThanOrEqualTo(500);
        }
    }

    @Test
    void posterUrlNotSentToLlm() {
        Movie movieWithPoster = Movie.builder()
                .id(1L).tmdbId(1).title("Movie 1").overview("Overview")
                .genres(List.of("Drama")).releaseYear(2020)
                .posterUrl("https://image.tmdb.org/t/p/w500/poster.jpg")
                .build();
        RankedCandidate c = new RankedCandidate(movieWithPoster, 0.8, 0.5, 0.75);

        ArgumentCaptor<String> userCaptor = ArgumentCaptor.forClass(String.class);
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(anyString())).thenReturn(systemSpec);
        when(systemSpec.user(userCaptor.capture())).thenReturn(userSpec);
        when(userSpec.call()).thenReturn(callSpec);
        when(callSpec.content()).thenReturn("[{\"movieId\":1,\"explanation\":\"Match.\"}]");

        explanationService.explain(List.of(c), "query");

        assertThat(userCaptor.getValue()).doesNotContain("https://image.tmdb.org");
    }

    @Test
    void llmFailureReturnsNullExplanations() {
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(anyString())).thenReturn(systemSpec);
        when(systemSpec.user(anyString())).thenReturn(userSpec);
        when(userSpec.call()).thenThrow(new RuntimeException("LLM unavailable"));

        List<ExplainedRecommendation> result =
                explanationService.explain(List.of(candidate(1L), candidate(2L)), "query");

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(r -> r.explanation() == null);
    }

    @Test
    void emptyInputReturnsEmptyList() {
        List<ExplainedRecommendation> result = explanationService.explain(List.of(), "query");
        assertThat(result).isEmpty();
        verifyNoInteractions(chatClient);
    }

    @Test
    void systemPromptContainsGroundingInstruction() {
        ArgumentCaptor<String> systemCaptor = wireChain("[{\"movieId\":1,\"explanation\":\"Match.\"}]");
        explanationService.explain(List.of(candidate(1L)), "thriller");
        assertThat(systemCaptor.getValue()).contains("ONLY on the movie data provided");
    }

    @Test
    void parsesJsonWrappedInThinkTagsAndProse() {
        wireChain("<think>Let me analyze the movie...</think>\nHere is the JSON:\n```json\n[{\"movieId\":1,\"explanation\":\"Tense thriller.\"}]\n```");
        List<ExplainedRecommendation> result =
                explanationService.explain(List.of(candidate(1L)), "thriller");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).explanation()).isEqualTo("Tense thriller.");
    }

    @Test
    void blankLlmResponseReturnsNullExplanations() {
        wireChain("   ");
        List<ExplainedRecommendation> result =
                explanationService.explain(List.of(candidate(1L)), "thriller");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).explanation()).isNull();
    }
}
