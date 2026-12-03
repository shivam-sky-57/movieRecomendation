package com.cinematch.ai;

import com.cinematch.entity.Movie;
import com.cinematch.entity.MovieEmbedding;
import com.cinematch.repository.MovieEmbeddingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmbeddingService {

    private final VectorStore vectorStore;
    private final MovieEmbeddingRepository movieEmbeddingRepository;
    @Transactional
    public void generateAndStore(Movie movie) {
        String sourceText = buildSourceText(movie);
        String redisKey = "movie-" + movie.getId();

        Document document = new Document(
                redisKey,
                sourceText,
                Map.of(
                        "movieId", movie.getId().toString(),
                        "title", movie.getTitle() != null ? movie.getTitle() : "",
                        "releaseYear", movie.getReleaseYear() != null ? movie.getReleaseYear().toString() : "",
                        "language", movie.getLanguage() != null ? movie.getLanguage() : ""
                )
        );

        vectorStore.add(List.of(document));

        MovieEmbedding embedding = movieEmbeddingRepository.findByMovieId(movie.getId())
                .map(existing -> {
                    existing.setSourceText(sourceText);
                    existing.setRedisKey(redisKey);
                    return existing;
                })
                .orElseGet(() -> MovieEmbedding.builder()
                        .movie(movie)
                        .sourceText(sourceText)
                        .redisKey(redisKey)
                        .build());

        movieEmbeddingRepository.save(embedding);
    }

    public List<Document> searchSimilar(String queryText, int topK) {
        return vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(queryText)
                        .topK(topK)
                        .build()
        );
    }

    public List<Document> searchSimilarToMovie(Long movieId, int topK) {
        return movieEmbeddingRepository.findByMovieId(movieId)
                .map(embedding -> {
                    List<Document> results = searchSimilar(embedding.getSourceText(), topK);
                    String selfKey = "movie-" + movieId;
                    return results.stream()
                            .filter(doc -> !selfKey.equals(doc.getId()))
                            .toList();
                })
                .orElse(List.of());
    }

    private String buildSourceText(Movie movie) {
        StringBuilder sb = new StringBuilder();
        if (movie.getTitle() != null) sb.append(movie.getTitle()).append(". ");
        if (movie.getOverview() != null) sb.append(movie.getOverview()).append(". ");
        if (movie.getGenres() != null && !movie.getGenres().isEmpty()) {
            sb.append("Genres: ").append(String.join(", ", movie.getGenres())).append(". ");
        }
        if (movie.getReleaseYear() != null) sb.append("Year: ").append(movie.getReleaseYear()).append(".");
        return sb.toString().trim();
    }
}
