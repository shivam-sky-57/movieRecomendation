CREATE TABLE recommendations (
    id         BIGSERIAL PRIMARY KEY,
    user_id    UUID      REFERENCES users(id) ON DELETE SET NULL,
    movie_id   BIGINT    NOT NULL REFERENCES movies(id) ON DELETE CASCADE,
    query_text TEXT,
    score      NUMERIC(5,4),
    reason     TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_recommendations_user_id ON recommendations(user_id);
