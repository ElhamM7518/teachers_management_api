CREATE TABLE students
(
    id                  BIGSERIAL PRIMARY KEY,
    name                VARCHAR(255) NOT NULL,
    photo               TEXT,
    phone_number        VARCHAR(50),
    parent_phone_number VARCHAR(50),
    description         TEXT
);