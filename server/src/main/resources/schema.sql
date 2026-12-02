-- TestAtlas 表结构（MySQL 8）

CREATE TABLE IF NOT EXISTS app_user (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  username      VARCHAR(32)  NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  nickname      VARCHAR(32)  NOT NULL,
  role          VARCHAR(16)  NOT NULL DEFAULT 'USER',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS category (
  id    BIGINT PRIMARY KEY AUTO_INCREMENT,
  code  VARCHAR(32) NOT NULL,
  name  VARCHAR(32) NOT NULL,
  sort  INT         NOT NULL DEFAULT 0,
  UNIQUE KEY uk_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS test_item (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  category_id BIGINT       NOT NULL,
  title       VARCHAR(120) NOT NULL,
  test_type   VARCHAR(24)  NOT NULL,
  target      VARCHAR(24)  NOT NULL,
  difficulty  TINYINT      NOT NULL DEFAULT 1,
  priority    VARCHAR(8)   NOT NULL DEFAULT 'P1',
  scenario    VARCHAR(64)  NOT NULL,
  tags        VARCHAR(255) NOT NULL DEFAULT '',
  steps       JSON         NOT NULL,
  expected    VARCHAR(500) NOT NULL,
  tools       VARCHAR(120) NOT NULL DEFAULT '',
  pitfalls    VARCHAR(500) NOT NULL DEFAULT '',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_title (title),
  KEY idx_type_target (test_type, target),
  KEY idx_difficulty (difficulty),
  KEY idx_category (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS project (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id      BIGINT       NOT NULL,
  title        VARCHAR(120) NOT NULL,
  product_type VARCHAR(64)  NOT NULL DEFAULT '',
  description  VARCHAR(1000) NOT NULL DEFAULT '',
  tags         VARCHAR(255) NOT NULL DEFAULT '',
  visibility   VARCHAR(16)  NOT NULL DEFAULT 'PRIVATE',
  created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_user (user_id),
  KEY idx_title (title)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS project_record (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT,
  project_id   BIGINT       NOT NULL,
  test_item_id BIGINT,
  result       VARCHAR(16)  NOT NULL DEFAULT 'PASS',
  how_tested   VARCHAR(2000) NOT NULL DEFAULT '',
  special_test VARCHAR(2000) NOT NULL DEFAULT '',
  created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_project (project_id),
  KEY idx_item (test_item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS requirement_analysis (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id     BIGINT      NOT NULL,
  project_id  BIGINT,
  raw_text    TEXT        NOT NULL,
  output_json JSON        NOT NULL,
  created_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS ai_config (
  id                BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id           BIGINT       NOT NULL,
  provider          VARCHAR(24)  NOT NULL,
  base_url          VARCHAR(255) NOT NULL,
  api_key_encrypted VARCHAR(500) NOT NULL,
  model             VARCHAR(64)  NOT NULL,
  enabled           TINYINT      NOT NULL DEFAULT 1,
  created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_provider (user_id, provider)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
