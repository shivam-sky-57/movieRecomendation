CREATE TYPE interaction_action AS ENUM (
    'WATCHED',
    'LIKED',
    'DISLIKED',
    'SKIPPED',
    'ADDED_TO_WATCHLIST'
);

CREATE TABLE user_interactions (
    id         BIGSERIAL          PRIMARY KEY,
    user_id    UUID               NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    movie_id   BIGINT             NOT NULL REFERENCES movies(id) ON DELETE CASCADE,
    action     interaction_action NOT NULL,
    rating     INTEGER            CHECK (rating BETWEEN 1 AND 10),
    created_at TIMESTAMP          NOT NULL DEFAULT now(),
    CONSTRAINT uq_user_movie_action UNIQUE (user_id, movie_id, action)
);

CREATE INDEX idx_interactions_user_id ON user_interactions(user_id);
