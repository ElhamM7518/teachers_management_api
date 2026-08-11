CREATE TABLE grading_titles
(
    id           BIGSERIAL PRIMARY KEY,
    class_id     BIGINT         NOT NULL REFERENCES classes (id) ON DELETE CASCADE,
    title        VARCHAR(255)   NOT NULL,
    coefficient  NUMERIC(10, 4) NOT NULL,
    color_index  INTEGER        NOT NULL
);

CREATE TABLE grading_items
(
    id                BIGSERIAL PRIMARY KEY,
    grading_title_id  BIGINT         NOT NULL REFERENCES grading_titles (id) ON DELETE CASCADE,
    title             VARCHAR(255)   NOT NULL,
    coefficient       NUMERIC(10, 4) NOT NULL
);

CREATE TABLE student_scores
(
    id                BIGSERIAL PRIMARY KEY,
    grading_title_id  BIGINT         NOT NULL REFERENCES grading_titles (id) ON DELETE CASCADE,
    grading_item_id   BIGINT         NOT NULL REFERENCES grading_items (id) ON DELETE CASCADE,
    student_id        BIGINT         NOT NULL REFERENCES students (id) ON DELETE CASCADE,
    score             NUMERIC(10, 4) NOT NULL,
    UNIQUE (grading_title_id, grading_item_id, student_id)
);

CREATE INDEX idx_grading_titles_class_id ON grading_titles (class_id);
CREATE INDEX idx_student_scores_student_id ON student_scores (student_id);
