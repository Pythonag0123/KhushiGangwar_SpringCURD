-- Student CRUD Application - Database Schema for PostgreSQL
-- Note: Execute this script after creating the student_db database

-- Drop existing table if it exists
DROP TABLE IF EXISTS students CASCADE;

-- Create students table
CREATE TABLE students (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    course VARCHAR(100) NOT NULL
);

-- Insert sample data
INSERT INTO students (name, email, course) VALUES
('John Doe', 'john.doe@example.com', 'Computer Science'),
('Jane Smith', 'jane.smith@example.com', 'Data Science'),
('Robert Johnson', 'robert.johnson@example.com', 'Web Development'),
('Emily Williams', 'emily.williams@example.com', 'Machine Learning'),
('Michael Brown', 'michael.brown@example.com', 'Cloud Computing');

-- Verify the table and data
SELECT * FROM students;
