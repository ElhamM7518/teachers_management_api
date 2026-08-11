CREATE TABLE users
(
    id            BIGSERIAL PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    photo_url     TEXT,
    password_hash TEXT,
    full_name     VARCHAR(255),
    role          VARCHAR(50)  NOT NULL,
    google_id     TEXT UNIQUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_email ON users (email);
