-- ============================================================
-- Online Learning Management System — SQLite Schema
-- TCS-403: Programming in Java | Team JAVA-IV-T193
-- ============================================================

PRAGMA foreign_keys = ON;

-- ------------------------------------------------------------
-- USERS
-- Stores all system users: Admin, Teacher, Student
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    user_id     INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT    NOT NULL,
    email       TEXT    NOT NULL UNIQUE,
    password    TEXT    NOT NULL,           -- store hashed password
    role        TEXT    NOT NULL CHECK (role IN ('ADMIN', 'TEACHER', 'STUDENT')),
    created_at  TEXT    DEFAULT (datetime('now'))
);

-- ------------------------------------------------------------
-- COURSES
-- Created by Teachers or Admins
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS courses (
    course_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    title       TEXT    NOT NULL,
    description TEXT,
    teacher_id  INTEGER NOT NULL,
    created_at  TEXT    DEFAULT (datetime('now')),
    FOREIGN KEY (teacher_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- ENROLLMENTS
-- Maps Students to Courses
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS enrollments (
    enrollment_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id      INTEGER NOT NULL,
    course_id       INTEGER NOT NULL,
    enrolled_at     TEXT    DEFAULT (datetime('now')),
    FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id)  REFERENCES courses(course_id) ON DELETE CASCADE,
    UNIQUE (student_id, course_id)  -- prevent duplicate enrollments
);

-- ------------------------------------------------------------
-- NOTES
-- Course materials uploaded by Teachers
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS notes (
    note_id     INTEGER PRIMARY KEY AUTOINCREMENT,
    course_id   INTEGER NOT NULL,
    title       TEXT    NOT NULL,
    content     TEXT,
    file_path   TEXT,                       -- optional file attachment
    uploaded_at TEXT    DEFAULT (datetime('now')),
    FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- ASSIGNMENTS
-- Created by Teachers, submitted by Students
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS assignments (
    assignment_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    course_id       INTEGER NOT NULL,
    title           TEXT    NOT NULL,
    description     TEXT,
    due_date        TEXT,
    max_marks       INTEGER DEFAULT 100,
    created_at      TEXT    DEFAULT (datetime('now')),
    FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- SUBMISSIONS
-- Student responses to Assignments
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS submissions (
    submission_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    assignment_id   INTEGER NOT NULL,
    student_id      INTEGER NOT NULL,
    content         TEXT,
    file_path       TEXT,
    marks_obtained  INTEGER DEFAULT NULL,   -- NULL until graded
    submitted_at    TEXT    DEFAULT (datetime('now')),
    FOREIGN KEY (assignment_id) REFERENCES assignments(assignment_id) ON DELETE CASCADE,
    FOREIGN KEY (student_id)    REFERENCES users(user_id) ON DELETE CASCADE,
    UNIQUE (assignment_id, student_id)      -- one submission per student per assignment
);

-- ------------------------------------------------------------
-- QUIZZES
-- Created by Teachers per Course
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS quizzes (
    quiz_id     INTEGER PRIMARY KEY AUTOINCREMENT,
    course_id   INTEGER NOT NULL,
    title       TEXT    NOT NULL,
    total_marks INTEGER DEFAULT 10,
    created_at  TEXT    DEFAULT (datetime('now')),
    FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- QUIZ QUESTIONS
-- Individual questions belonging to a Quiz
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS quiz_questions (
    question_id     INTEGER PRIMARY KEY AUTOINCREMENT,
    quiz_id         INTEGER NOT NULL,
    question_text   TEXT    NOT NULL,
    option_a        TEXT    NOT NULL,
    option_b        TEXT    NOT NULL,
    option_c        TEXT    NOT NULL,
    option_d        TEXT    NOT NULL,
    correct_option  TEXT    NOT NULL CHECK (correct_option IN ('A','B','C','D')),
    marks           INTEGER DEFAULT 1,
    FOREIGN KEY (quiz_id) REFERENCES quizzes(quiz_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- QUIZ ATTEMPTS
-- Student attempts at a Quiz, with score
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS quiz_attempts (
    attempt_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    quiz_id         INTEGER NOT NULL,
    student_id      INTEGER NOT NULL,
    score           INTEGER DEFAULT 0,
    attempted_at    TEXT    DEFAULT (datetime('now')),
    FOREIGN KEY (quiz_id)    REFERENCES quizzes(quiz_id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES users(user_id)   ON DELETE CASCADE,
    UNIQUE (quiz_id, student_id)            -- one attempt per student per quiz
);

-- ------------------------------------------------------------
-- SEED DATA — Default Admin account
-- password: admin123 (in production, store as hash)
-- ------------------------------------------------------------
INSERT OR IGNORE INTO users (name, email, password, role)
VALUES ('Administrator', 'admin@lms.com', 'admin123', 'ADMIN');
