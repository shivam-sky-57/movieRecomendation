package com.cinematch.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "movie_embeddings")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovieEmbedding {

    @Id
    @Column(name = "movie_id")
    private Long movieId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "movie_id")
    private Movie movie;

    @Column(name = "source_text", nullable = false, columnDefinition = "TEXT")
    private String sourceText;

    @Column(name = "redis_key", nullable = false, length = 500)
    private String redisKey;
}
