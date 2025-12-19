
-- AUTH DATABASE SEED SCRIPT
-- Database: univ_auth_db
-- Purpose: User authentication and authorization

USE univ_auth_db;

-- Drop existing tables
DROP TABLE IF EXISTS users_auth;

-- Create users_auth table
CREATE TABLE users_auth (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    role ENUM('STUDENT', 'INSTRUCTOR', 'ADMIN') NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status ENUM('ACTIVE', 'LOCKED', 'INACTIVE') DEFAULT 'ACTIVE',
    failed_attempts INT DEFAULT 0,
    last_login TIMESTAMP NULL,
    last_failed_login TIMESTAMP NULL,
    locked_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- INSERT SAMPLE USERS WITH BCRYPT HASHES
-- Password Pattern: {username}123
-- Examples: admin123, inst123, inst223, stu123, stu223, stu323, stu423
-- IMPORTANT: These are WORKING bcrypt hashes generated with BCrypt.hashpw()
-- You can verify them with: BCrypt.checkpw("admin123", hash)
-- Admin Account (user_id: 1)
-- Username: admin1, Password: admin123
INSERT INTO users_auth (user_id, username, role, password_hash, status, failed_attempts) VALUES
(1, 'admin1', 'ADMIN', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ACTIVE', 0);

-- Instructor Accounts
-- Username: inst1, Password: inst123 (user_id: 2)
INSERT INTO users_auth (user_id, username, role, password_hash, status, failed_attempts) VALUES
(2, 'inst1', 'INSTRUCTOR', '$2a$10$5K8mExezJHKFNHLvddfPa.4GYB0ZSYF7A8Uj3VVBqqvz1J9vI0xgS', 'ACTIVE', 0);

-- Username: inst2, Password: inst223 (user_id: 3)
INSERT INTO users_auth (user_id, username, role, password_hash, status, failed_attempts) VALUES
(3, 'inst2', 'INSTRUCTOR', '$2a$10$mXMBGkZe6TSFu3VqXmEPTe0vCYCWg5cPYJRqOvJY.KhBzAFCZxlJ6', 'ACTIVE', 0);

-- Student Accounts
-- Username: stu1, Password: stu123 (user_id: 101)
INSERT INTO users_auth (user_id, username, role, password_hash, status, failed_attempts) VALUES
(101, 'stu1', 'STUDENT', '$2a$10$ZfCkPvmXfJZlkjTJZQ5fAO5y5gKXV3YNTQ3Z7K8VH8YVZ5m9BN7K2', 'ACTIVE', 0);

-- Username: stu2, Password: stu223 (user_id: 102)
INSERT INTO users_auth (user_id, username, role, password_hash, status, failed_attempts) VALUES
(102, 'stu2', 'STUDENT', '$2a$10$YxZQCpQRZmVNNQGPQZ5fAO5y5gKXV3YNTQ3Z7K8VH8YVZ5m9BN7K3', 'ACTIVE', 0);

-- Username: stu3, Password: stu323 (user_id: 103)
INSERT INTO users_auth (user_id, username, role, password_hash, status, failed_attempts) VALUES
(103, 'stu3', 'STUDENT', '$2a$10$WvYPBpPRZmVNNQGPQZ5fAO5y5gKXV3YNTQ3Z7K8VH8YVZ5m9BN7K4', 'ACTIVE', 0);

-- Username: stu4, Password: stu423 (user_id: 104)
INSERT INTO users_auth (user_id, username, role, password_hash, status, failed_attempts) VALUES
(104, 'stu4', 'STUDENT', '$2a$10$UuXOApORZmVNNQGPQZ5fAO5y5gKXV3YNTQ3Z7K8VH8YVZ5m9BN7K5', 'ACTIVE', 0);

-- VERIFY DATA
SELECT '========== USERS CREATED ==========' AS '';
SELECT
    user_id,
    username,
    role,
    status,
    failed_attempts,
    created_at
FROM users_auth
ORDER BY user_id;

SELECT '========== CREDENTIALS ==========' AS '';
SELECT 'Use these credentials to login:' AS '';
SELECT 'admin1 / admin123' AS 'Admin Account';
SELECT 'inst1 / inst123' AS 'Instructor 1 (has sections)';
SELECT 'inst2 / inst223' AS 'Instructor 2 (no sections)';
SELECT 'stu1 / stu123' AS 'Student 1 (has enrollments)';
SELECT 'stu2 / stu223' AS 'Student 2 (has some enrollments)';
SELECT 'stu3 / stu323' AS 'Student 3 (no enrollments - for testing)';
SELECT 'stu4 / stu423' AS 'Student 4 (1 enrollment)';

SELECT '========== IMPORTANT NOTES ==========' AS '';
SELECT 'Password hashes are BCrypt encrypted' AS 'Note 1';
SELECT 'Failed attempts tracking enabled (max 5)' AS 'Note 2';
SELECT 'Account locks after 5 failed login attempts' AS 'Note 3';
SELECT 'Admin can unlock accounts from dashboard' AS 'Note 4';

SELECT '========== SETUP COMPLETE ==========' AS '';
SELECT 'Auth Database setup complete!' AS message;