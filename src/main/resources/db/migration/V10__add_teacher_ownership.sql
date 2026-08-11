ALTER TABLE classes
    ADD COLUMN IF NOT EXISTS owner_id BIGINT REFERENCES users (id) ON DELETE CASCADE;

ALTER TABLE students
    ADD COLUMN IF NOT EXISTS created_by BIGINT REFERENCES users (id) ON DELETE CASCADE;

-- Backfill existing rows to the first user when present (local/dev data)
UPDATE classes
SET owner_id = (SELECT id FROM users ORDER BY id LIMIT 1)
WHERE owner_id IS NULL
  AND EXISTS (SELECT 1 FROM users);

UPDATE students
SET created_by = (SELECT id FROM users ORDER BY id LIMIT 1)
WHERE created_by IS NULL
  AND EXISTS (SELECT 1 FROM users);

CREATE INDEX IF NOT EXISTS idx_classes_owner_id ON classes (owner_id);
CREATE INDEX IF NOT EXISTS idx_students_created_by ON students (created_by);
