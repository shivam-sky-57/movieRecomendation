CREATE TABLE movies (
    id           BIGSERIAL    PRIMARY KEY,
    tmdb_id      INTEGER      NOT NULL UNIQUE,
    title        VARCHAR(500) NOT NULL,
    overview     TEXT,
    genres       JSONB,
    release_year INTEGER,
    runtime      INTEGER,
    language     VARCHAR(10),
    vote_average NUMERIC(3,1),
    poster_url   VARCHAR(1000)
);

CREATE INDEX idx_movies_release_year ON movies(release_year);
CREATE INDEX idx_movies_language     ON movies(language);
CREATE INDEX idx_movies_vote_average ON movies(vote_average);
