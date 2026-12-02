
CREATE TABLE users (
                       id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       username VARCHAR(50) NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE media_entries (
                               id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                               title VARCHAR(255) NOT NULL,
                               description TEXT,
                               type VARCHAR(20) NOT NULL
                                   CHECK (type IN ('MOVIE', 'SERIES', 'GAME')),
                               genre VARCHAR(100),
                               release_year INTEGER NOT NULL,
                               age_restriction INTEGER NOT NULL
                                   CHECK (age_restriction >= 0),
                               creator_id INTEGER NOT NULL,

                               CONSTRAINT fk_media_creator
                                   FOREIGN KEY (creator_id)
                                       REFERENCES users(id)
                                       ON DELETE CASCADE
);


CREATE TABLE ratings (
                         id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         user_id INTEGER NOT NULL,
                         media_id INTEGER NOT NULL,
                         stars INTEGER NOT NULL
                             CHECK (stars BETWEEN 1 AND 5),
                         comment TEXT,
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         confirmed BOOLEAN NOT NULL DEFAULT FALSE,

                         CONSTRAINT fk_rating_user
                             FOREIGN KEY (user_id)
                                 REFERENCES users(id)
                                 ON DELETE CASCADE,

                         CONSTRAINT fk_rating_media
                             FOREIGN KEY (media_id)
                                 REFERENCES media_entries(id)
                                 ON DELETE CASCADE
);


CREATE INDEX idx_media_title ON media_entries(title);
CREATE INDEX idx_media_creator ON media_entries(creator_id);
CREATE INDEX idx_rating_user ON ratings(user_id);
CREATE INDEX idx_rating_media ON ratings(media_id);

SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
ORDER BY table_name;

CREATE TABLE auth_tokens (
                             token_hash VARCHAR(64) PRIMARY KEY,
                             user_id INTEGER NOT NULL REFERENCES users(id)
                                 ON DELETE CASCADE,
                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             expires_at TIMESTAMP NOT NULL
);