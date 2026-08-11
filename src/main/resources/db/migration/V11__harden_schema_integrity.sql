-- Harden ownership, indexes, and safe domain constraints without changing API contracts.

-- 1) Ownership must always be present (app already treats these as required).
-- Drop orphan rows that cannot be owned (only possible for leftover pre-auth data).
DELETE FROM classes WHERE owner_id IS NULL;
DELETE FROM students WHERE created_by IS NULL;

ALTER TABLE classes
    ALTER COLUMN owner_id SET NOT NULL;

ALTER TABLE students
    ALTER COLUMN created_by SET NOT NULL;

-- 2) Normalize invalid schedule duration (weekday is the recurring day and must not
--    be overwritten from datetime — clients send one datetime time with multiple weekdays).
UPDATE class_schedules
SET duration = 1
WHERE duration IS NULL OR duration <= 0;

UPDATE class_tests
SET deadline_date_time = start_date_time
WHERE deadline_date_time < start_date_time;

UPDATE grading_titles
SET coefficient = 0
WHERE coefficient < 0;

UPDATE grading_items
SET coefficient = 0
WHERE coefficient < 0;

-- 3) Fix denormalized student_scores.grading_title_id when it disagrees with the item's title.
UPDATE student_scores ss
SET grading_title_id = gi.grading_title_id
FROM grading_items gi
WHERE ss.grading_item_id = gi.id
  AND ss.grading_title_id IS DISTINCT FROM gi.grading_title_id;

-- Keep one row per (item, student) if duplicates exist after the fix above.
DELETE FROM student_scores a
    USING student_scores b
WHERE a.grading_item_id = b.grading_item_id
  AND a.student_id = b.student_id
  AND a.id > b.id;

-- True business uniqueness for scores (title remains for API compatibility / reads).
ALTER TABLE student_scores
    DROP CONSTRAINT IF EXISTS uk_student_scores_item_student;
ALTER TABLE student_scores
    ADD CONSTRAINT uk_student_scores_item_student UNIQUE (grading_item_id, student_id);

-- 4) Missing FK / query indexes
CREATE INDEX IF NOT EXISTS idx_attendance_class_id ON attendance (class_id);
CREATE INDEX IF NOT EXISTS idx_attendance_student_id ON attendance (student_id);
CREATE INDEX IF NOT EXISTS idx_attendance_class_date ON attendance (class_id, date);
CREATE INDEX IF NOT EXISTS idx_class_schedules_class_id ON class_schedules (class_id);
CREATE INDEX IF NOT EXISTS idx_grading_items_grading_title_id ON grading_items (grading_title_id);
CREATE INDEX IF NOT EXISTS idx_student_scores_grading_item_id ON student_scores (grading_item_id);
CREATE INDEX IF NOT EXISTS idx_test_completion_student_id ON test_completion (student_id);

-- 5) Safe CHECK constraints (data normalized above first)
ALTER TABLE class_schedules
    DROP CONSTRAINT IF EXISTS chk_class_schedules_duration_positive;
ALTER TABLE class_schedules
    ADD CONSTRAINT chk_class_schedules_duration_positive CHECK (duration > 0);

ALTER TABLE class_schedules
    DROP CONSTRAINT IF EXISTS chk_class_schedules_weekday;
ALTER TABLE class_schedules
    ADD CONSTRAINT chk_class_schedules_weekday CHECK (weekday BETWEEN 1 AND 7);

ALTER TABLE class_tests
    DROP CONSTRAINT IF EXISTS chk_class_tests_deadline_after_start;
ALTER TABLE class_tests
    ADD CONSTRAINT chk_class_tests_deadline_after_start CHECK (deadline_date_time >= start_date_time);

ALTER TABLE grading_titles
    DROP CONSTRAINT IF EXISTS chk_grading_titles_coefficient_non_negative;
ALTER TABLE grading_titles
    ADD CONSTRAINT chk_grading_titles_coefficient_non_negative CHECK (coefficient >= 0);

ALTER TABLE grading_items
    DROP CONSTRAINT IF EXISTS chk_grading_items_coefficient_non_negative;
ALTER TABLE grading_items
    ADD CONSTRAINT chk_grading_items_coefficient_non_negative CHECK (coefficient >= 0);
