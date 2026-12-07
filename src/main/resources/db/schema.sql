CREATE TABLE IF NOT EXISTS user (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) NOT NULL UNIQUE,
 email VARCHAR(100) NOT NULL UNIQUE, phone VARCHAR(30), password VARCHAR(255) NOT NULL,
 nickname VARCHAR(50), avatar VARCHAR(255), gender INT, birthday DATE,
 user_type INT NOT NULL DEFAULT 1, status INT NOT NULL DEFAULT 1,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS consultation_session (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,user_id BIGINT NOT NULL,session_title VARCHAR(200),
 started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,last_emotion_analysis TEXT,last_emotion_updated_at TIMESTAMP NULL,
 FOREIGN KEY(user_id) REFERENCES user(id)
);
CREATE TABLE IF NOT EXISTS consultation_message (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,session_id BIGINT NOT NULL,sender_type INT NOT NULL,
 message_type INT NOT NULL DEFAULT 1,content TEXT NOT NULL,emotion_tag VARCHAR(50),ai_model VARCHAR(200),
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(session_id) REFERENCES consultation_session(id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS emotion_diary (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,user_id BIGINT NOT NULL,diary_date DATE NOT NULL,
 mood_score INT NOT NULL,dominant_emotion VARCHAR(50),emotion_triggers VARCHAR(1000),diary_content TEXT,
 sleep_quality INT,stress_level INT,ai_emotion_analysis TEXT,ai_analysis_updated_at TIMESTAMP NULL,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(user_id) REFERENCES user(id)
);
CREATE TABLE IF NOT EXISTS knowledge_category (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,category_name VARCHAR(100) NOT NULL,parent_id BIGINT,
 sort_order INT DEFAULT 0,category_code VARCHAR(50),description TEXT,status TINYINT DEFAULT 1,
 created_at DATETIME DEFAULT CURRENT_TIMESTAMP,updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS revoked_token (
 token_hash VARCHAR(64) PRIMARY KEY,expires_at TIMESTAMP NOT NULL
);
INSERT INTO knowledge_category(category_name,sort_order)
 SELECT '心理健康',0 WHERE NOT EXISTS (SELECT 1 FROM knowledge_category);
