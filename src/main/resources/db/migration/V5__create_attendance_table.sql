CREATE TABLE attendance (
   id BIGSERIAL PRIMARY KEY,
   class_id   BIGINT NOT NULL REFERENCES classes(id) ON DELETE CASCADE,
   student_id BIGINT NOT NULL REFERENCES students(id) ON DELETE CASCADE,
   date DATE NOT NULL,
   is_present BOOLEAN NOT NULL DEFAULT FALSE,
   UNIQUE(class_id, date, student_id)
);