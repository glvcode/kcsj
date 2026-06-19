CREATE DATABASE IF NOT EXISTS campus_im DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE campus_im;

DROP TABLE IF EXISTS file_records;
DROP TABLE IF EXISTS messages;
DROP TABLE IF EXISTS friendships;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(100) NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE friendships (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    friend_username VARCHAR(50) NOT NULL,
    remark VARCHAR(100) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_friendship (username, friend_username)
);

CREATE TABLE messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sender VARCHAR(50) NOT NULL,
    receiver VARCHAR(50) NOT NULL,
    type VARCHAR(20) NOT NULL,
    content TEXT NOT NULL,
    is_read TINYINT(1) NOT NULL DEFAULT 0,
    read_time DATETIME DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE file_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sender VARCHAR(50) NOT NULL,
    receiver VARCHAR(50) NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    saved_name VARCHAR(255) NOT NULL,
    file_size BIGINT NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO users (username, password, nickname) VALUES
('alice', '123456', 'Alice'),
('bob', '123456', 'Bob'),
('tom', '123456', 'Tom'),
('jack', '123456', 'Jack');

INSERT INTO friendships (username, friend_username, remark) VALUES
('alice', 'bob', 'Bob'),
('alice', 'tom', 'Tom'),
('alice', 'jack', 'Jack'),
('bob', 'alice', 'Alice'),
('bob', 'tom', 'Tom'),
('tom', 'alice', 'Alice'),
('tom', 'bob', 'Bob'),
('jack', 'alice', 'Alice');
