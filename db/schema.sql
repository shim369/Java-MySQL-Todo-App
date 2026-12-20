-- Schema for a new installation. Run it inside the target database.
CREATE TABLE IF NOT EXISTS todo (
  id         INT          NOT NULL AUTO_INCREMENT PRIMARY KEY,
  taskname   VARCHAR(255) NOT NULL,
  taskurl    VARCHAR(255) NOT NULL DEFAULT '',
  completed  BOOLEAN      NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
