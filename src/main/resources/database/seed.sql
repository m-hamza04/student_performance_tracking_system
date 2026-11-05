-- Initial seed data for testing and demonstration

-- Users
INSERT INTO users (id, name, email, password_hash, role) VALUES
(1, 'System Admin', 'admin@sptews.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN'),
(2, 'Dr. Sarah Johnson', 'sarah@sptews.com', 'cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416', 'TEACHER'),
(3, 'Prof. Ahmed Khan', 'ahmed@sptews.com', 'cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416', 'TEACHER'),
(4, 'Ali Hassan', 'ali@sptews.com', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', 'STUDENT'),
(5, 'Fatima Zahra', 'fatima@sptews.com', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', 'STUDENT'),
(6, 'Omar Farooq', 'omar@sptews.com', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', 'STUDENT'),
(7, 'Ayesha Malik', 'ayesha@sptews.com', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', 'STUDENT'),
(8, 'Bilal Ahmad', 'bilal@sptews.com', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', 'STUDENT');

-- Teachers
INSERT INTO teachers (user_id, department) VALUES
(2, 'Computer Science'),
(3, 'Mathematics');

-- Students
INSERT INTO students (user_id, roll_number, department, semester) VALUES
(4, 'CS-2024-001', 'Computer Science', 3),
(5, 'CS-2024-002', 'Computer Science', 3),
(6, 'MT-2024-001', 'Mathematics', 2),
(7, 'CS-2024-003', 'Computer Science', 3),
(8, 'MT-2024-002', 'Mathematics', 2);

-- Courses
INSERT INTO courses (id, code, name, credit_hours, teacher_id) VALUES
(1, 'CS-301', 'Object-Oriented Analysis and Design', 3, 2),
(2, 'MT-201', 'Linear Algebra', 3, 3);

-- Enrollments
INSERT INTO enrollments (id, student_id, course_id) VALUES
(1, 4, 1),
(2, 5, 1),
(3, 7, 1),
(4, 6, 2),
(5, 8, 2),
(6, 4, 2);

-- Assessments Course 1
INSERT INTO assessments (id, course_id, title, type, total_marks, weight_percent) VALUES
(1, 1, 'Quiz 1', 'QUIZ', 10.0, 10.0),
(2, 1, 'Midterm Exam', 'MIDTERM', 50.0, 30.0),
(3, 1, 'Assignment 1', 'ASSIGNMENT', 20.0, 10.0);

-- Assessments Course 2
INSERT INTO assessments (id, course_id, title, type, total_marks, weight_percent) VALUES
(4, 2, 'Quiz 1', 'QUIZ', 10.0, 10.0),
(5, 2, 'Midterm Exam', 'MIDTERM', 50.0, 30.0);

-- Attendance for Enrollment 1 (Ali Hassan - Course 1): 5 Present, 5 Absent -> 50% Critical
INSERT INTO attendance (enrollment_id, class_date, status) VALUES
(1, '2024-09-02', 'PRESENT'),
(1, '2024-09-04', 'ABSENT'),
(1, '2024-09-09', 'PRESENT'),
(1, '2024-09-11', 'ABSENT'),
(1, '2024-09-16', 'PRESENT'),
(1, '2024-09-18', 'ABSENT'),
(1, '2024-09-23', 'PRESENT'),
(1, '2024-09-25', 'ABSENT'),
(1, '2024-09-30', 'PRESENT'),
(1, '2024-10-02', 'ABSENT');

-- Attendance for Enrollment 2 (Fatima Zahra - Course 1): 8 Present, 2 Absent -> 80%
INSERT INTO attendance (enrollment_id, class_date, status) VALUES
(2, '2024-09-02', 'PRESENT'),
(2, '2024-09-04', 'PRESENT'),
(2, '2024-09-09', 'PRESENT'),
(2, '2024-09-11', 'ABSENT'),
(2, '2024-09-16', 'PRESENT'),
(2, '2024-09-18', 'PRESENT'),
(2, '2024-09-23', 'PRESENT'),
(2, '2024-09-25', 'ABSENT'),
(2, '2024-09-30', 'PRESENT'),
(2, '2024-10-02', 'PRESENT');

-- Attendance for Enrollment 3 (Ayesha Malik - Course 1): 7 Present, 3 Absent -> 70% Warning
INSERT INTO attendance (enrollment_id, class_date, status) VALUES
(3, '2024-09-02', 'PRESENT'),
(3, '2024-09-04', 'PRESENT'),
(3, '2024-09-09', 'ABSENT'),
(3, '2024-09-11', 'PRESENT'),
(3, '2024-09-16', 'PRESENT'),
(3, '2024-09-18', 'ABSENT'),
(3, '2024-09-23', 'PRESENT'),
(3, '2024-09-25', 'ABSENT'),
(3, '2024-09-30', 'PRESENT'),
(3, '2024-10-02', 'PRESENT');

-- Attendance for Enrollment 4, 5, 6
INSERT INTO attendance (enrollment_id, class_date, status) VALUES
(4, '2024-09-03', 'PRESENT'),
(4, '2024-09-05', 'PRESENT'),
(4, '2024-09-10', 'PRESENT'),
(5, '2024-09-03', 'PRESENT'),
(5, '2024-09-05', 'PRESENT'),
(5, '2024-09-10', 'PRESENT'),
(6, '2024-09-03', 'PRESENT'),
(6, '2024-09-05', 'ABSENT'),
(6, '2024-09-10', 'PRESENT');

-- Grades for Enrollment 1 (Ali Hassan - Course 1): 3/10 (30%), 15/50 (30%), 8/20 (40%) -> Avg 33.3% Low marks
INSERT INTO grades (enrollment_id, assessment_id, obtained_marks) VALUES
(1, 1, 3.0),
(1, 2, 15.0),
(1, 3, 8.0);

-- Grades for Enrollment 2 (Fatima Zahra - Course 1): 9/10 (90%), 42/50 (84%), 18/20 (90%) -> Good
INSERT INTO grades (enrollment_id, assessment_id, obtained_marks) VALUES
(2, 1, 9.0),
(2, 2, 42.0),
(2, 3, 18.0);

-- Grades for Enrollment 3 (Ayesha Malik - Course 1): 8/10 (80%), 25/50 (50%), 6/20 (30%) -> Strictly Declining
INSERT INTO grades (enrollment_id, assessment_id, obtained_marks) VALUES
(3, 1, 8.0),
(3, 2, 25.0),
(3, 3, 6.0);

-- Grades for Enrollment 4 & 5
INSERT INTO grades (enrollment_id, assessment_id, obtained_marks) VALUES
(4, 4, 8.0),
(4, 5, 38.0),
(5, 4, 7.5),
(5, 5, 35.0);
