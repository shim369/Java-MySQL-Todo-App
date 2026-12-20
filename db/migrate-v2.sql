-- Upgrades a v1 todo table (id, taskname, taskurl) to v2. Run it once, after a backup.

-- v1 always inserted id 0. Move that row first: AUTO_INCREMENT would renumber it
-- to 1 and could collide with an existing row.
SET @next_id = (SELECT COALESCE(MAX(id), 0) + 1 FROM todo);
UPDATE todo SET id = @next_id WHERE id = 0;
UPDATE todo SET taskurl = '' WHERE taskurl IS NULL;

ALTER TABLE todo
  CONVERT TO CHARACTER SET utf8mb4,
  MODIFY id INT NOT NULL AUTO_INCREMENT,
  MODIFY taskname VARCHAR(255) NOT NULL,
  MODIFY taskurl VARCHAR(255) NOT NULL DEFAULT '',
  ADD COLUMN completed BOOLEAN NOT NULL DEFAULT FALSE,
  -- Existing rows get the time of the migration.
  ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
