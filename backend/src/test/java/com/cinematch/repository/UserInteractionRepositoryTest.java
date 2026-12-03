package com.cinematch.repository;

import com.cinematch.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class UserInteractionRepositoryTest {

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
    }

    @Autowired UserRepository userRepository;
    @Autowired MovieRepository movieRepository;
    @Autowired UserInteractionRepository interactionRepository;

    UUID userId;
    Long movieId1, movieId2, movieId3;

    @BeforeEach
    void setUp() {
        interactionRepository.deleteAll();
        movieRepository.deleteAll();
        userRepository.deleteAll();

        User user = userRepository.save(User.builder()
                .email("user@test.com").passwordHash("hash").name("Test User").build());
        userId = user.getId();

        Movie m1 = movieRepository.save(Movie.builder().tmdbId(101).title("Movie 1").build());
        Movie m2 = movieRepository.save(Movie.builder().tmdbId(102).title("Movie 2").build());
        Movie m3 = movieRepository.save(Movie.builder().tmdbId(103).title("Movie 3").build());
        movieId1 = m1.getId();
        movieId2 = m2.getId();
        movieId3 = m3.getId();

        interactionRepository.saveAll(List.of(
                UserInteraction.builder().userId(userId).movieId(movieId1).action(InteractionAction.WATCHED).build(),
                UserInteraction.builder().userId(userId).movieId(movieId2).action(InteractionAction.LIKED).build(),
                UserInteraction.builder().userId(userId).movieId(movieId3).action(InteractionAction.DISLIKED).build()
        ));
    }

    @Test
    void findMovieIdsForExclusion() {
        Set<Long> excluded = interactionRepository.findMovieIdsByUserIdAndActionIn(
                userId, List.of(InteractionAction.WATCHED, InteractionAction.DISLIKED));
        assertThat(excluded).containsExactlyInAnyOrder(movieId1, movieId3);
        assertThat(excluded).doesNotContain(movieId2);
    }

    @Test
    void findByUserIdAndMovieIdAndAction() {
        Optional<UserInteraction> found = interactionRepository
                .findByUserIdAndMovieIdAndAction(userId, movieId1, InteractionAction.WATCHED);
        assertThat(found).isPresent();
        assertThat(found.get().getMovieId()).isEqualTo(movieId1);
    }

    @Test
    void findNonExistentInteractionReturnsEmpty() {
        Optional<UserInteraction> found = interactionRepository
                .findByUserIdAndMovieIdAndAction(UUID.randomUUID(), movieId1, InteractionAction.LIKED);
        assertThat(found).isEmpty();
    }
}
