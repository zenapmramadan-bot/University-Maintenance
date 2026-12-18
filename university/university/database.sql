CREATE DATABASE IF NOT EXISTS university_maintenance;
USE university_maintenance;

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    email VARCHAR(150) UNIQUE,
    password VARCHAR(255),
    role VARCHAR(20)
);

CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100)
);

CREATE TABLE reports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150),
    description VARCHAR(1000),
    location VARCHAR(200),
    status VARCHAR(30) DEFAULT 'PENDING',
    user_id BIGINT,
    category_id BIGINT,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    content VARCHAR(1000),
    report_id BIGINT,
    user_id BIGINT,
    FOREIGN KEY (report_id) REFERENCES reports(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

INSERT INTO categories (name) VALUES
('Computers'), ('Electricity'), ('Lighting'),
('Air Conditioning'), ('Furniture'), ('Plumbing'), ('Other');

-- Register STUDENT and STAFF accounts from the website.
-- Create the ADMIN account separately after setting its BCrypt password.
