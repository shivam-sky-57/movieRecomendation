package com.cinematch.repository;

import com.cinematch.entity.Movie;
import com.cinematch.repository.spec.MovieSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class MovieRepositoryTest {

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

    @Autowired
    MovieRepository movieRepository;

    @BeforeEach
    void setUp() {
        movieRepository.deleteAll();
        movieRepository.saveAll(List.of(
                Movie.builder().tmdbId(1).title("Drama Film").genres(List.of("Drama")).language("en").releaseYear(2015).runtime(120).voteAverage(new BigDecimal("7.5")).build(),
                Movie.builder().tmdbId(2).title("French Thriller").genres(List.of("Thriller")).language("fr").releaseYear(2018).runtime(95).voteAverage(new BigDecimal("8.0")).build(),
                Movie.builder().tmdbId(3).title("Short Comedy").genres(List.of("Comedy")).language("en").releaseYear(2020).runtime(80).voteAverage(new BigDecimal("6.0")).build(),
                Movie.builder().tmdbId(4).title("Old Drama").genres(List.of("Drama")).language("en").releaseYear(2005).runtime(150).voteAverage(new BigDecimal("7.0")).build(),
                Movie.builder().tmdbId(5).title("Action Film").genres(List.of("Action")).language("en").releaseYear(2022).runtime(110).voteAverage(new BigDecimal("5.5")).build()
        ));
    }

    @Test
    void filterByLanguage() {
        var spec = MovieSpecification.withFilters(null, "fr", null, null, null, null);
        Page<Movie> result = movieRepository.findAll(spec, PageRequest.of(0, 10));
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("French Thriller");
    }

    @Test
    void filterByYearRange() {
        var spec = MovieSpecification.withFilters(null, null, 2015, 2019, null, null);
        Page<Movie> result = movieRepository.findAll(spec, PageRequest.of(0, 10));
        assertThat(result.getContent()).hasSize(2);
    }

    @Test
    void filterByMinRating() {
        var spec = MovieSpecification.withFilters(null, null, null, null, null, 7.5);
        Page<Movie> result = movieRepository.findAll(spec, PageRequest.of(0, 10));
        assertThat(result.getContent()).allMatch(m -> m.getVoteAverage().compareTo(new BigDecimal("7.5")) >= 0);
    }

    @Test
    void filterByMaxRuntime() {
        var spec = MovieSpecification.withFilters(null, null, null, null, 100, null);
        Page<Movie> result = movieRepository.findAll(spec, PageRequest.of(0, 10));
        assertThat(result.getContent()).allMatch(m -> m.getRuntime() <= 100);
    }

    @Test
    void findAllByIdIn() {
        List<Movie> all = movieRepository.findAll();
        List<Long> ids = List.of(all.get(0).getId(), all.get(2).getId());
        List<Movie> found = movieRepository.findAllByIdIn(ids);
        assertThat(found).hasSize(2);
    }
}
