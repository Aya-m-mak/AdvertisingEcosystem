CREATE TABLE IF NOT EXISTS students (
    student_id VARCHAR(30) PRIMARY KEY,
    password_hash VARCHAR(100) NOT NULL
);