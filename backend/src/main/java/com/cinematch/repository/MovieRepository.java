package com.cinematch.repository;

import com.cinematch.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long>, JpaSpecificationExecutor<Movie> {

    Optional<Movie> findByTmdbId(Integer tmdbId);

    List<Movie> findAllByIdIn(List<Long> ids);

    @Modifying
    @Query(value = """
        INSERT INTO movies (tmdb_id, title, overview, genres, release_year, runtime, language, vote_average, poster_url)
        VALUES (:tmdbId, :title, :overview, CAST(:genres AS jsonb), :releaseYear, :runtime, :language, :voteAverage, :posterUrl)
        ON CONFLICT (tmdb_id) DO UPDATE SET
            title        = EXCLUDED.title,
            overview     = EXCLUDED.overview,
            genres       = EXCLUDED.genres,
            release_year = EXCLUDED.release_year,
            runtime      = EXCLUDED.runtime,
            language     = EXCLUDED.language,
            vote_average = EXCLUDED.vote_average,
            poster_url   = EXCLUDED.poster_url
        """, nativeQuery = true)
    void upsertMovie(
            @Param("tmdbId") Integer tmdbId,
            @Param("title") String title,
            @Param("overview") String overview,
            @Param("genres") String genres,
            @Param("releaseYear") Integer releaseYear,
            @Param("runtime") Integer runtime,
            @Param("language") String language,
            @Param("voteAverage") BigDecimal voteAverage,
            @Param("posterUrl") String posterUrl
    );
}
