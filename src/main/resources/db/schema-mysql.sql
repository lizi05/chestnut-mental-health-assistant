CREATE TABLE IF NOT EXISTS knowledge_article (
 id VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci PRIMARY KEY,title VARCHAR(200) NOT NULL,content MEDIUMTEXT NOT NULL,
 category_id BIGINT NOT NULL,summary VARCHAR(1000),tags VARCHAR(500),cover_image VARCHAR(500),
 author_id BIGINT NOT NULL,status INT NOT NULL DEFAULT 0,read_count BIGINT NOT NULL DEFAULT 0,
 published_at TIMESTAMP NULL,created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(category_id) REFERENCES knowledge_category(id),FOREIGN KEY(author_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS knowledge_article_chunk (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 article_id VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
 chunk_index INT NOT NULL,
 content TEXT NOT NULL,
 embedding TEXT NOT NULL,
 embedding_model VARCHAR(100) NOT NULL,
 UNIQUE KEY uk_article_chunk (article_id, chunk_index),
 FOREIGN KEY(article_id) REFERENCES knowledge_article(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
