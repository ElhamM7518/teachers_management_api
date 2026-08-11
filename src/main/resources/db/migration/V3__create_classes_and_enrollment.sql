CREATE TABLE classes
(
    id               BIGSERIAL PRIMARY KEY,
    name             VARCHAR(255) NOT NULL,
    photo_url        TEXT,
    description      TEXT,
    grade_input_type VARCHAR(50) NOT NULL
);
CREATE TABLE class_schedules
(
    id         BIGSERIAL PRIMARY KEY,
    class_id   BIGINT NOT NULL REFERENCES classes(id) ON DELETE CASCADE,
    date_time  TIMESTAMP NOT NULL,
    duration   INTEGER NOT NULL,
    weekday    INTEGER NOT NULL
);
CREATE TABLE class_students
(
    class_id   BIGINT NOT NULL REFERENCES classes(id) ON DELETE CASCADE,
    student_id BIGINT NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    PRIMARY KEY (class_id, student_id)
);
