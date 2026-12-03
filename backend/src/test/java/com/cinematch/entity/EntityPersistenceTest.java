package com.cinematch.entity;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class EntityPersistenceTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("cinematch_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.enabled", () -> "true");
    }

    @Autowired
    TestEntityManager em;

    @Test
    void persistAndRetrieveUser() {
        User user = User.builder()
                .email("test@example.com")
                .passwordHash("$2a$10$hash")
                .name("Test User")
                .role(UserRole.USER)
                .build();

        User saved = em.persistAndFlush(user);
        em.clear();

        User found = em.find(User.class, saved.getId());
        assertThat(found).isNotNull();
        assertThat(found.getEmail()).isEqualTo("test@example.com");
        assertThat(found.getRole()).isEqualTo(UserRole.USER);
        assertThat(found.getId()).isInstanceOf(UUID.class);
    }

    @Test
    void persistAndRetrieveMovie() {
        Movie movie = Movie.builder()
                .tmdbId(12345)
                .title("Test Movie")
                .overview("A test overview")
                .genres(List.of("Drama", "Thriller"))
                .releaseYear(2020)
                .runtime(120)
                .language("en")
                .voteAverage(new BigDecimal("7.5"))
                .posterUrl("https://example.com/poster.jpg")
                .build();

        Movie saved = em.persistAndFlush(movie);
        em.clear();

        Movie found = em.find(Movie.class, saved.getId());
        assertThat(found).isNotNull();
        assertThat(found.getTitle()).isEqualTo("Test Movie");
        assertThat(found.getGenres()).containsExactly("Drama", "Thriller");
        assertThat(found.getVoteAverage()).isEqualByComparingTo("7.5");
    }

    @Test
    void persistAndRetrieveMovieEmbedding() {
        Movie movie = em.persistAndFlush(Movie.builder()
                .tmdbId(99999)
                .title("Embedding Movie")
                .build());

        MovieEmbedding embedding = MovieEmbedding.builder()
                .movie(movie)
                .sourceText("Embedding Movie. Drama. 2021.")
                .redisKey("movie-" + movie.getId())
                .build();

        em.persistAndFlush(embedding);
        em.clear();

        MovieEmbedding found = em.find(MovieEmbedding.class, movie.getId());
        assertThat(found).isNotNull();
        assertThat(found.getRedisKey()).isEqualTo("movie-" + movie.getId());
        assertThat(found.getSourceText()).contains("Embedding Movie");
    }

    @Test
    void persistAndRetrieveUserInteraction() {
        User user = em.persistAndFlush(User.builder()
                .email("inter@example.com")
                .passwordHash("hash")
                .name("Interaction User")
                .build());

        Movie movie = em.persistAndFlush(Movie.builder()
                .tmdbId(11111)
                .title("Interaction Movie")
                .build());

        UserInteraction interaction = UserInteraction.builder()
                .userId(user.getId())
                .movieId(movie.getId())
                .action(InteractionAction.LIKED)
                .rating(8)
                .build();

        UserInteraction saved = em.persistAndFlush(interaction);
        em.clear();

        UserInteraction found = em.find(UserInteraction.class, saved.getId());
        assertThat(found).isNotNull();
        assertThat(found.getAction()).isEqualTo(InteractionAction.LIKED);
        assertThat(found.getRating()).isEqualTo(8);
    }

    @Test
    void persistAndRetrieveRecommendation() {
        Movie movie = em.persistAndFlush(Movie.builder()
                .tmdbId(22222)
                .title("Recommended Movie")
                .build());

        Recommendation rec = Recommendation.builder()
                .movieId(movie.getId())
                .queryText("slow burn thriller")
                .score(new BigDecimal("0.8750"))
                .reason("This matches your request because...")
                .build();

        Recommendation saved = em.persistAndFlush(rec);
        em.clear();

        Recommendation found = em.find(Recommendation.class, saved.getId());
        assertThat(found).isNotNull();
        assertThat(found.getScore()).isEqualByComparingTo("0.8750");
        assertThat(found.getReason()).contains("matches");
        assertThat(found.getUserId()).isNull(); // anonymous
    }
}
