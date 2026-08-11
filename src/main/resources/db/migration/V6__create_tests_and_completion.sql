CREATE TABLE class_tests
(
    id                   BIGSERIAL PRIMARY KEY,
    class_id             BIGINT       NOT NULL REFERENCES classes (id) ON DELETE CASCADE,
    title                VARCHAR(255) NOT NULL,
    start_date_time      TIMESTAMP    NOT NULL,
    deadline_date_time   TIMESTAMP    NOT NULL
);

CREATE TABLE test_completion
(
    test_id      BIGINT  NOT NULL REFERENCES class_tests (id) ON DELETE CASCADE,
    student_id   BIGINT  NOT NULL REFERENCES students (id) ON DELETE CASCADE,
    is_completed BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (test_id, student_id)
);

CREATE INDEX idx_class_tests_class_id ON class_tests (class_id);
