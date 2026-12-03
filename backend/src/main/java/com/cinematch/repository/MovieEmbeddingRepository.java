package com.cinematch.repository;

import com.cinematch.entity.MovieEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MovieEmbeddingRepository extends JpaRepository<MovieEmbedding, Long> {

    Optional<MovieEmbedding> findByMovieId(Long movieId);
}
