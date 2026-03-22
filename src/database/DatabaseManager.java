package database;

import java.sql.*;

/**
 * DatabaseManager
 * Handles SQLite connection and schema initialization for the LMS.
 * Uses the Singleton pattern — only one connection is active at a time.
 *
 * Usage:
 *   Connection conn = DatabaseManager.getInstance().getConnection();
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:lms.db";
    private static DatabaseManager instance;
    private Connection connection;

    // Private constructor — use getInstance()
    private DatabaseManager() {
        try {
            // Load SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                "SQLite JDBC driver not found!\n" +
                "Fix: Download sqlite-jdbc.jar from https://github.com/xerial/sqlite-jdbc/releases\n" +
                "Then add it to IntelliJ: File → Project Structure → Libraries → + → Java", e);
        }

        try {
            connection = DriverManager.getConnection(DB_URL);

            // Enable foreign key enforcement (off by default in SQLite)
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }

            System.out.println("[DB] Connected to SQLite: lms.db");
            initializeSchema();

        } catch (SQLException e) {
            throw new RuntimeException("[DB] Connection failed: " + e.getMessage(), e);
        }
    }

    /** Returns the single shared instance */
    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /** Returns the active Connection */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Creates all tables if they don't already exist.
     * Safe to call on every startup.
     */
    private void initializeSchema() throws SQLException {
        String[] tables = {

            // USERS
            """
            CREATE TABLE IF NOT EXISTS users (
                user_id    INTEGER PRIMARY KEY AUTOINCREMENT,
                name       TEXT    NOT NULL,
                email      TEXT    NOT NULL UNIQUE,
                password   TEXT    NOT NULL,
                role       TEXT    NOT NULL CHECK (role IN ('ADMIN','TEACHER','STUDENT')),
                created_at TEXT    DEFAULT (datetime('now'))
            )
            """,

            // COURSES
            """
            CREATE TABLE IF NOT EXISTS courses (
                course_id   INTEGER PRIMARY KEY AUTOINCREMENT,
                title       TEXT    NOT NULL,
                description TEXT,
                teacher_id  INTEGER NOT NULL,
                created_at  TEXT    DEFAULT (datetime('now')),
                FOREIGN KEY (teacher_id) REFERENCES users(user_id) ON DELETE CASCADE
            )
            """,

            // ENROLLMENTS
            """
            CREATE TABLE IF NOT EXISTS enrollments (
                enrollment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                student_id    INTEGER NOT NULL,
                course_id     INTEGER NOT NULL,
                enrolled_at   TEXT    DEFAULT (datetime('now')),
                FOREIGN KEY (student_id) REFERENCES users(user_id)    ON DELETE CASCADE,
                FOREIGN KEY (course_id)  REFERENCES courses(course_id) ON DELETE CASCADE,
                UNIQUE (student_id, course_id)
            )
            """,

            // NOTES
            """
            CREATE TABLE IF NOT EXISTS notes (
                note_id     INTEGER PRIMARY KEY AUTOINCREMENT,
                course_id   INTEGER NOT NULL,
                title       TEXT    NOT NULL,
                content     TEXT,
                file_path   TEXT,
                uploaded_at TEXT    DEFAULT (datetime('now')),
                FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE
            )
            """,

            // ASSIGNMENTS
            """
            CREATE TABLE IF NOT EXISTS assignments (
                assignment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                course_id     INTEGER NOT NULL,
                title         TEXT    NOT NULL,
                description   TEXT,
                due_date      TEXT,
                max_marks     INTEGER DEFAULT 100,
                created_at    TEXT    DEFAULT (datetime('now')),
                FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE
            )
            """,

            // SUBMISSIONS
            """
            CREATE TABLE IF NOT EXISTS submissions (
                submission_id  INTEGER PRIMARY KEY AUTOINCREMENT,
                assignment_id  INTEGER NOT NULL,
                student_id     INTEGER NOT NULL,
                content        TEXT,
                file_path      TEXT,
                marks_obtained INTEGER DEFAULT NULL,
                submitted_at   TEXT    DEFAULT (datetime('now')),
                FOREIGN KEY (assignment_id) REFERENCES assignments(assignment_id) ON DELETE CASCADE,
                FOREIGN KEY (student_id)    REFERENCES users(user_id)             ON DELETE CASCADE,
                UNIQUE (assignment_id, student_id)
            )
            """,

            // QUIZZES
            """
            CREATE TABLE IF NOT EXISTS quizzes (
                quiz_id     INTEGER PRIMARY KEY AUTOINCREMENT,
                course_id   INTEGER NOT NULL,
                title       TEXT    NOT NULL,
                total_marks INTEGER DEFAULT 10,
                created_at  TEXT    DEFAULT (datetime('now')),
                FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE
            )
            """,

            // QUIZ QUESTIONS
            """
            CREATE TABLE IF NOT EXISTS quiz_questions (
                question_id    INTEGER PRIMARY KEY AUTOINCREMENT,
                quiz_id        INTEGER NOT NULL,
                question_text  TEXT    NOT NULL,
                option_a       TEXT    NOT NULL,
                option_b       TEXT    NOT NULL,
                option_c       TEXT    NOT NULL,
                option_d       TEXT    NOT NULL,
                correct_option TEXT    NOT NULL CHECK (correct_option IN ('A','B','C','D')),
                marks          INTEGER DEFAULT 1,
                FOREIGN KEY (quiz_id) REFERENCES quizzes(quiz_id) ON DELETE CASCADE
            )
            """,

            // QUIZ ATTEMPTS
            """
            CREATE TABLE IF NOT EXISTS quiz_attempts (
                attempt_id   INTEGER PRIMARY KEY AUTOINCREMENT,
                quiz_id      INTEGER NOT NULL,
                student_id   INTEGER NOT NULL,
                score        INTEGER DEFAULT 0,
                attempted_at TEXT    DEFAULT (datetime('now')),
                FOREIGN KEY (quiz_id)    REFERENCES quizzes(quiz_id) ON DELETE CASCADE,
                FOREIGN KEY (student_id) REFERENCES users(user_id)   ON DELETE CASCADE,
                UNIQUE (quiz_id, student_id)
            )
            """
        };

        try (Statement stmt = connection.createStatement()) {
            for (String sql : tables) {
                stmt.execute(sql);
            }
        }

        // Seed default admin if not present
        seedAdmin();
        System.out.println("[DB] Schema ready.");
    }

    /**
     * Inserts a default Admin account on first run.
     * Email: admin@lms.com | Password: admin123
     */
    private void seedAdmin() throws SQLException {
        String check = "SELECT COUNT(*) FROM users WHERE role = 'ADMIN'";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(check)) {
            if (rs.getInt(1) == 0) {
                String insert = "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = connection.prepareStatement(insert)) {
                    ps.setString(1, "Administrator");
                    ps.setString(2, "admin@lms.com");
                    ps.setString(3, "admin123");   // TODO: hash before storing
                    ps.setString(4, "ADMIN");
                    ps.executeUpdate();
                    System.out.println("[DB] Default admin created: admin@lms.com / admin123");
                }
            }
        }
    }

    /** Closes the database connection gracefully */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
