CREATE TABLE movie_embeddings (
    movie_id    BIGINT       PRIMARY KEY REFERENCES movies(id) ON DELETE CASCADE,
    source_text TEXT         NOT NULL,
    -- redis_key stores the key used in Redis (text-embedding-004 = 768 dims)
    redis_key   VARCHAR(500) NOT NULL
);
