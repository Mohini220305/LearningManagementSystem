package dao;

import database.DatabaseManager;
import models.Quiz;
import models.QuizAttempt;
import models.QuizQuestion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuizDAO {
    private final Connection conn;

    public QuizDAO() { this.conn = DatabaseManager.getInstance().getConnection(); }

    // ── Quiz CRUD ─────────────────────────────────────────────

    public int createQuiz(Quiz quiz) {
        String sql = "INSERT INTO quizzes (course_id, title, total_marks) VALUES (?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, quiz.getCourseId());
            ps.setString(2, quiz.getTitle());
            ps.setInt(3, quiz.getTotalMarks());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public boolean addQuestion(QuizQuestion q) {
        String sql = "INSERT INTO quiz_questions (quiz_id, question_text, option_a, option_b, option_c, option_d, correct_option, marks) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, q.getQuizId());
            ps.setString(2, q.getQuestionText());
            ps.setString(3, q.getOptionA());
            ps.setString(4, q.getOptionB());
            ps.setString(5, q.getOptionC());
            ps.setString(6, q.getOptionD());
            ps.setString(7, q.getCorrectOption());
            ps.setInt(8, q.getMarks());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Quiz> getQuizzesByTeacher(int teacherId) {
        String sql = """
            SELECT qz.*, c.title AS course_title FROM quizzes qz
            JOIN courses c ON qz.course_id = c.course_id
            WHERE c.teacher_id = ? ORDER BY qz.created_at DESC
        """;
        return queryQuizzes(sql, teacherId);
    }

    public List<Quiz> getQuizzesByStudent(int studentId) {
        String sql = """
            SELECT qz.*, c.title AS course_title FROM quizzes qz
            JOIN courses c ON qz.course_id = c.course_id
            JOIN enrollments e ON e.course_id = c.course_id
            WHERE e.student_id = ? ORDER BY qz.created_at DESC
        """;
        return queryQuizzes(sql, studentId);
    }

    public List<QuizQuestion> getQuestions(int quizId) {
        List<QuizQuestion> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM quiz_questions WHERE quiz_id = ? ORDER BY question_id")) {
            ps.setInt(1, quizId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapQuestion(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean deleteQuiz(int quizId) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM quizzes WHERE quiz_id = ?")) {
            ps.setInt(1, quizId); return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ── Attempts ──────────────────────────────────────────────

    public boolean saveAttempt(int quizId, int studentId, int score) {
        String sql = "INSERT OR REPLACE INTO quiz_attempts (quiz_id, student_id, score) VALUES (?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quizId); ps.setInt(2, studentId); ps.setInt(3, score);
            ps.executeUpdate(); return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public QuizAttempt getAttempt(int quizId, int studentId) {
        String sql = """
            SELECT qa.*, qz.title AS quiz_title, qz.total_marks, u.name AS student_name
            FROM quiz_attempts qa
            JOIN quizzes qz ON qa.quiz_id = qz.quiz_id
            JOIN users u ON qa.student_id = u.user_id
            WHERE qa.quiz_id = ? AND qa.student_id = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quizId); ps.setInt(2, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapAttempt(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<QuizAttempt> getAttemptsByStudent(int studentId) {
        String sql = """
            SELECT qa.*, qz.title AS quiz_title, qz.total_marks, u.name AS student_name
            FROM quiz_attempts qa
            JOIN quizzes qz ON qa.quiz_id = qz.quiz_id
            JOIN users u ON qa.student_id = u.user_id
            WHERE qa.student_id = ? ORDER BY qa.attempted_at DESC
        """;
        List<QuizAttempt> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapAttempt(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<QuizAttempt> getAttemptsByQuiz(int quizId) {
        String sql = """
            SELECT qa.*, qz.title AS quiz_title, qz.total_marks, u.name AS student_name
            FROM quiz_attempts qa
            JOIN quizzes qz ON qa.quiz_id = qz.quiz_id
            JOIN users u ON qa.student_id = u.user_id
            WHERE qa.quiz_id = ? ORDER BY qa.score DESC
        """;
        List<QuizAttempt> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quizId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapAttempt(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // ── Helpers ───────────────────────────────────────────────

    private List<Quiz> queryQuizzes(String sql, int param) {
        List<Quiz> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, param);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapQuiz(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private Quiz mapQuiz(ResultSet rs) throws SQLException {
        Quiz q = new Quiz();
        q.setQuizId(rs.getInt("quiz_id"));
        q.setCourseId(rs.getInt("course_id"));
        q.setCourseTitle(rs.getString("course_title"));
        q.setTitle(rs.getString("title"));
        q.setTotalMarks(rs.getInt("total_marks"));
        q.setCreatedAt(rs.getString("created_at"));
        return q;
    }

    private QuizQuestion mapQuestion(ResultSet rs) throws SQLException {
        QuizQuestion q = new QuizQuestion();
        q.setQuestionId(rs.getInt("question_id"));
        q.setQuizId(rs.getInt("quiz_id"));
        q.setQuestionText(rs.getString("question_text"));
        q.setOptionA(rs.getString("option_a"));
        q.setOptionB(rs.getString("option_b"));
        q.setOptionC(rs.getString("option_c"));
        q.setOptionD(rs.getString("option_d"));
        q.setCorrectOption(rs.getString("correct_option"));
        q.setMarks(rs.getInt("marks"));
        return q;
    }

    private QuizAttempt mapAttempt(ResultSet rs) throws SQLException {
        QuizAttempt a = new QuizAttempt();
        a.setAttemptId(rs.getInt("attempt_id"));
        a.setQuizId(rs.getInt("quiz_id"));
        a.setQuizTitle(rs.getString("quiz_title"));
        a.setStudentId(rs.getInt("student_id"));
        a.setStudentName(rs.getString("student_name"));
        a.setScore(rs.getInt("score"));
        a.setTotalMarks(rs.getInt("total_marks"));
        a.setAttemptedAt(rs.getString("attempted_at"));
        return a;
    }
}
