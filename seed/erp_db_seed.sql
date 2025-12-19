-- ERP DATABASE SEED SCRIPT
-- Database: univ_erp_db
-- Purpose: Student records, courses, enrollments, grades

USE univ_erp_db;

-- Drop existing tables (in order to handle foreign keys)
DROP TABLE IF EXISTS grades;
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS sections;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS instructors;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS settings;

-- CREATE TABLES

-- Students table (linked to auth DB via user_id)
CREATE TABLE students (
    student_id INT PRIMARY KEY,
    user_id INT UNIQUE NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    program VARCHAR(100),
    year INT DEFAULT 1,
    enrollment_year INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Instructors table (linked to auth DB via user_id)
CREATE TABLE instructors (
    instructor_id INT PRIMARY KEY,
    user_id INT UNIQUE NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    department VARCHAR(100),
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Courses table
CREATE TABLE courses (
    course_id INT PRIMARY KEY AUTO_INCREMENT,
    course_code VARCHAR(20) UNIQUE NOT NULL,
    title VARCHAR(200) NOT NULL,
    credits INT NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Sections table
CREATE TABLE sections (
    section_id INT PRIMARY KEY AUTO_INCREMENT,
    course_id INT NOT NULL,
    instructor_id INT,
    section_number VARCHAR(10) NOT NULL,
    semester ENUM('Fall', 'Spring', 'Summer') NOT NULL,
    year INT NOT NULL,
    day_of_week VARCHAR(50),
    time_slot VARCHAR(50),
    room VARCHAR(50),
    capacity INT NOT NULL,
    enrolled_count INT DEFAULT 0,
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE,
    FOREIGN KEY (instructor_id) REFERENCES instructors(instructor_id) ON DELETE SET NULL
);

-- Enrollments table
CREATE TABLE enrollments (
    enrollment_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    section_id INT NOT NULL,
    enrollment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('ENROLLED', 'DROPPED', 'COMPLETED') DEFAULT 'ENROLLED',
    drop_deadline DATE,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (section_id) REFERENCES sections(section_id) ON DELETE CASCADE,
    UNIQUE KEY unique_enrollment (student_id, section_id)
);

-- Grades table
CREATE TABLE grades (
    grade_id INT PRIMARY KEY AUTO_INCREMENT,
    enrollment_id INT NOT NULL,
    quiz_score DECIMAL(5,2),
    midterm_score DECIMAL(5,2),
    endsem_score DECIMAL(5,2),
    final_grade VARCHAR(5),
    grade_point DECIMAL(3,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id) ON DELETE CASCADE
);

-- Settings table (for maintenance mode, etc.)
CREATE TABLE settings (
    setting_key VARCHAR(100) PRIMARY KEY,
    setting_value VARCHAR(500),
    description TEXT,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);


-- INSERT SAMPLE DATA
-- Insert Students (user_id must match auth DB)
INSERT INTO students (student_id, user_id, full_name, program, year, enrollment_year) VALUES
(101, 101, 'John Doe', 'B.Tech Computer Science', 3, 2022),
(102, 102, 'Jane Smith', 'B.Tech Computer Science', 3, 2022),
(103, 103, 'Mike Johnson', 'B.Tech Computer Science', 2, 2023),
(104, 104, 'Emily Davis', 'B.Tech Computer Science', 2, 2023);

-- Insert Instructors (user_id must match auth DB)
INSERT INTO instructors (instructor_id, user_id, full_name, department, email) VALUES
(2, 2, 'Dr. Robert Williams', 'Computer Science', 'r.williams@univ.edu'),
(3, 3, 'Dr. Sarah Brown', 'Mathematics', 's.brown@univ.edu');

-- Insert Courses
INSERT INTO courses (course_code, title, credits, description) VALUES
('CS101', 'Introduction to Programming', 4, 'Basic programming concepts using Java'),
('CS201', 'Data Structures', 4, 'Fundamental data structures and algorithms'),
('CS301', 'Database Systems', 4, 'Database design, SQL, and transactions'),
('CS401', 'Software Engineering', 4, 'Software development lifecycle and practices'),
('CS501', 'Operating Systems', 4, 'OS concepts, processes, and memory management'),
('MATH101', 'Calculus I', 4, 'Differential and integral calculus'),
('MATH201', 'Linear Algebra', 4, 'Vectors, matrices, and linear transformations'),
('PHY101', 'Physics I', 4, 'Mechanics and thermodynamics'),
('ENG101', 'Technical Writing', 3, 'Professional and technical communication');

-- Insert Sections (for Fall 2024)
INSERT INTO sections (course_id, instructor_id, section_number, semester, year, day_of_week, time_slot, room, capacity, enrolled_count) VALUES
-- CS101 sections
(1, 2, 'CS101-01', 'Fall', 2024, 'Monday', '09:00-10:30', 'LH-101', 50, 2),
(1, 2, 'CS101-02', 'Fall', 2024, 'Wednesday', '09:00-10:30', 'LH-102', 50, 0),

-- CS201 sections
(2, 2, 'CS201-01', 'Fall', 2024, 'Tuesday', '11:00-12:30', 'LH-201', 40, 2),
(2, NULL, 'CS201-02', 'Fall', 2024, 'Thursday', '11:00-12:30', 'LH-202', 40, 0),

-- CS301 sections
(3, 2, 'CS301-01', 'Fall', 2024, 'Monday', '14:00-15:30', 'LH-301', 35, 2),

-- CS401 sections (no instructor assigned yet)
(4, NULL, 'CS401-01', 'Fall', 2024, 'Wednesday', '14:00-15:30', 'LH-401', 30, 0),

-- MATH101 sections
(6, 3, 'MATH101-01', 'Fall', 2024, 'Tuesday', '09:00-10:30', 'LH-501', 45, 1),

-- MATH201 sections
(7, 3, 'MATH201-01', 'Fall', 2024, 'Thursday', '14:00-15:30', 'LH-601', 40, 1),

-- Small capacity section (for testing full enrollment)
(5, NULL, 'CS501-01', 'Fall', 2024, 'Friday', '11:00-12:30', 'LH-701', 2, 0);

-- Insert Enrollments (stu1 and stu2 have enrollments, stu3 and stu4 do not)
INSERT INTO enrollments (student_id, section_id, status) VALUES
(101, 1, 'ENROLLED'),  -- CS101-01
(101, 3, 'ENROLLED'),  -- CS201-01
(101, 5, 'ENROLLED'),  -- CS301-01
(101, 7, 'ENROLLED');  -- MATH101-01
INSERT INTO enrollments (student_id, section_id, status) VALUES
(102, 1, 'ENROLLED'),  -- CS101-01
(102, 3, 'ENROLLED');  -- CS201-01
INSERT INTO enrollments (student_id, section_id, status) VALUES
(104, 8, 'ENROLLED');  -- MATH201-01
INSERT INTO grades (enrollment_id, quiz_score, midterm_score, endsem_score, final_grade, grade_point) VALUES
(1, 85.00, 88.00, 90.00, 'A', 4.00),   -- CS101: Final = (85*0.2)+(88*0.3)+(90*0.5) = 88.4
(2, 78.00, 82.00, 85.00, 'B', 3.00);   -- CS201: Final = (78*0.2)+(82*0.3)+(85*0.5) = 82.7
INSERT INTO grades (enrollment_id, quiz_score, midterm_score, endsem_score) VALUES
(3, 90.00, 85.00, NULL);  -- CS301: Incomplete
INSERT INTO grades (enrollment_id, quiz_score, midterm_score, endsem_score, final_grade, grade_point) VALUES
(5, 92.00, 89.00, 94.00, 'A', 4.00);   -- CS101

INSERT INTO grades (enrollment_id, quiz_score, midterm_score, endsem_score, final_grade, grade_point) VALUES
(7, 75.00, 78.00, 80.00, 'B', 3.00);   -- MATH201

INSERT INTO settings (setting_key, setting_value, description) VALUES
('maintenance_mode', 'OFF', 'System maintenance mode flag');

-- VERIFY DATA

SELECT '========== STUDENTS ==========' AS '';
SELECT student_id, user_id, full_name, program, year FROM students ORDER BY student_id;

SELECT '========== INSTRUCTORS ==========' AS '';
SELECT instructor_id, user_id, full_name, department FROM instructors ORDER BY instructor_id;

SELECT '========== COURSES ==========' AS '';
SELECT course_id, course_code, title, credits FROM courses ORDER BY course_code;

SELECT '========== SECTIONS ==========' AS '';
SELECT section_id, course_code, section_number, semester, year,
       day_of_week, time_slot, capacity, enrolled_count
FROM sections s
JOIN courses c ON s.course_id = c.course_id
ORDER BY section_id;

SELECT '========== ENROLLMENTS ==========' AS '';
SELECT e.enrollment_id, s.full_name as student, c.course_code, e.status
FROM enrollments e
JOIN students s ON e.student_id = s.student_id
JOIN sections sec ON e.section_id = sec.section_id
JOIN courses c ON sec.course_id = c.course_id
ORDER BY e.enrollment_id;

SELECT '========== GRADES ==========' AS '';
SELECT g.grade_id, s.full_name as student, c.course_code,
       g.quiz_score, g.midterm_score, g.endsem_score, g.final_grade
FROM grades g
JOIN enrollments e ON g.enrollment_id = e.enrollment_id
JOIN students s ON e.student_id = s.student_id
JOIN sections sec ON e.section_id = sec.section_id
JOIN courses c ON sec.course_id = c.course_id
ORDER BY g.grade_id;

SELECT '========== SETTINGS ==========' AS '';
SELECT * FROM settings;

SELECT '========== SETUP COMPLETE ==========' AS '';
SELECT 'ERP Database setup complete!' AS message;