package com.cinematch.integration;

import com.cinematch.config.TmdbProperties;
import com.cinematch.integration.tmdb.TmdbApiException;
import com.cinematch.integration.tmdb.TmdbClient;
import com.cinematch.integration.tmdb.TmdbMovieResponse;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TmdbClientTest {

    MockWebServer mockWebServer;
    TmdbClient client;

    private static final String POPULAR_RESPONSE = """
            {
              "page": 1,
              "results": [
                {
                  "id": 1234,
                  "title": "Test Movie",
                  "overview": "A great test movie",
                  "original_language": "en",
                  "vote_average": 7.5,
                  "release_date": "2021-05-15",
                  "poster_path": "/poster.jpg",
                  "genre_ids": [28, 12]
                }
              ],
              "total_pages": 1,
              "total_results": 1
            }
            """;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        TmdbProperties props = new TmdbProperties();
        props.setApiKey("test-api-key");
        props.setBaseUrl(mockWebServer.url("/").toString().replaceAll("/$", ""));
        client = new TmdbClient(props);
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void fetchPopularMovies_deserializesCorrectly() {
        mockWebServer.enqueue(new MockResponse()
                .setBody(POPULAR_RESPONSE)
                .addHeader("Content-Type", "application/json"));

        List<TmdbMovieResponse> results = client.fetchPopularMovies(1).collectList().block();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).id()).isEqualTo(1234);
        assertThat(results.get(0).title()).isEqualTo("Test Movie");
        assertThat(results.get(0).releaseYear()).isEqualTo(2021);
        assertThat(results.get(0).posterUrl()).isEqualTo("https://image.tmdb.org/t/p/w500/poster.jpg");
    }

    @Test
    void fetchPopularMovies_404_throwsTmdbApiException() {
        mockWebServer.enqueue(new MockResponse().setResponseCode(404));

        assertThatThrownBy(() ->
                client.fetchPopularMovies(1).collectList().block())
                .isInstanceOf(TmdbApiException.class);
    }

    @Test
    void fetchPopularMovies_apiKeyNotInBody() throws InterruptedException {
        mockWebServer.enqueue(new MockResponse()
                .setBody(POPULAR_RESPONSE)
                .addHeader("Content-Type", "application/json"));

        client.fetchPopularMovies(1).collectList().block();

        RecordedRequest request = mockWebServer.takeRequest();
        // API key should be in Authorization header, not URL
        assertThat(request.getPath()).doesNotContain("test-api-key");
        assertThat(request.getHeader("Authorization")).contains("Bearer test-api-key");
    }

    @Test
    void fetchMovieDetails_deserializesCorrectly() {
        String detailResponse = """
                {
                  "id": 5678,
                  "title": "Detail Movie",
                  "overview": "Detail overview",
                  "original_language": "fr",
                  "vote_average": 8.0,
                  "release_date": "2020-01-10",
                  "runtime": 110,
                  "genres": [{"id": 18, "name": "Drama"}],
                  "poster_path": "/detail.jpg"
                }
                """;
        mockWebServer.enqueue(new MockResponse()
                .setBody(detailResponse)
                .addHeader("Content-Type", "application/json"));

        TmdbMovieResponse result = client.fetchMovieDetails(5678).block();

        assertThat(result).isNotNull();
        assertThat(result.title()).isEqualTo("Detail Movie");
        assertThat(result.runtime()).isEqualTo(110);
        assertThat(result.genres()).hasSize(1);
        assertThat(result.genres().get(0).name()).isEqualTo("Drama");
    }
}
