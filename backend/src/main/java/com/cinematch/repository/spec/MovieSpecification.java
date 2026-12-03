package com.cinematch.repository.spec;

import com.cinematch.entity.Movie;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class MovieSpecification {

    private MovieSpecification() {}

    public static Specification<Movie> withFilters(
            String genre,
            String language,
            Integer yearFrom,
            Integer yearTo,
            Integer maxRuntime,
            Double minRating
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (genre != null && !genre.isBlank()) {
                // JSONB contains check using native cast
                predicates.add(cb.isTrue(
                        cb.function("jsonb_exists",
                                Boolean.class,
                                root.get("genres"),
                                cb.literal(genre))
                ));
            }

            if (language != null && !language.isBlank()) {
                predicates.add(cb.equal(root.get("language"), language));
            }

            if (yearFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("releaseYear"), yearFrom));
            }

            if (yearTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("releaseYear"), yearTo));
            }

            if (maxRuntime != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("runtime"), maxRuntime));
            }

            if (minRating != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("voteAverage"), BigDecimal.valueOf(minRating)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
