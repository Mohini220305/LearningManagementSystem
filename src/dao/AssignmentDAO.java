package dao;

import database.DatabaseManager;
import models.Assignment;
import models.Submission;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AssignmentDAO {
    private final Connection conn;

    public AssignmentDAO() { this.conn = DatabaseManager.getInstance().getConnection(); }

    public boolean createAssignment(Assignment a) {
        String sql = "INSERT INTO assignments (course_id, title, description, due_date, max_marks) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, a.getCourseId());
            ps.setString(2, a.getTitle());
            ps.setString(3, a.getDescription());
            ps.setString(4, a.getDueDate());
            ps.setInt(5, a.getMaxMarks());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Assignment> getAssignmentsByCourse(int courseId) {
        String sql = """
            SELECT a.*, c.title AS course_title FROM assignments a
            JOIN courses c ON a.course_id = c.course_id
            WHERE a.course_id = ? ORDER BY a.due_date
        """;
        return queryAssignments(sql, courseId);
    }

    public List<Assignment> getAssignmentsByTeacher(int teacherId) {
        String sql = """
            SELECT a.*, c.title AS course_title FROM assignments a
            JOIN courses c ON a.course_id = c.course_id
            WHERE c.teacher_id = ? ORDER BY a.due_date
        """;
        return queryAssignments(sql, teacherId);
    }

    public List<Assignment> getAssignmentsByStudent(int studentId) {
        String sql = """
            SELECT a.*, c.title AS course_title FROM assignments a
            JOIN courses c ON a.course_id = c.course_id
            JOIN enrollments e ON e.course_id = c.course_id
            WHERE e.student_id = ? ORDER BY a.due_date
        """;
        return queryAssignments(sql, studentId);
    }

    public boolean deleteAssignment(int id) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM assignments WHERE assignment_id = ?")) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean submitAssignment(Submission s) {
        String sql = "INSERT OR REPLACE INTO submissions (assignment_id, student_id, content, file_path, file_name) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getAssignmentId());
            ps.setInt(2, s.getStudentId());
            ps.setString(3, s.getContent());
            ps.setString(4, s.getFilePath());
            ps.setString(5, s.getFileName());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean gradeSubmission(int submissionId, int marks) {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE submissions SET marks_obtained = ? WHERE submission_id = ?")) {
            ps.setInt(1, marks); ps.setInt(2, submissionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Submission> getSubmissionsForAssignment(int assignmentId) {
        String sql = """
            SELECT s.*, u.name AS student_name, a.max_marks, a.title AS assignment_title
            FROM submissions s
            JOIN users u ON s.student_id = u.user_id
            JOIN assignments a ON s.assignment_id = a.assignment_id
            WHERE s.assignment_id = ?
        """;
        List<Submission> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, assignmentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapSubmission(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Submission getStudentSubmission(int assignmentId, int studentId) {
        String sql = """
            SELECT s.*, u.name AS student_name, a.max_marks, a.title AS assignment_title
            FROM submissions s
            JOIN users u ON s.student_id = u.user_id
            JOIN assignments a ON s.assignment_id = a.assignment_id
            WHERE s.assignment_id = ? AND s.student_id = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, assignmentId); ps.setInt(2, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapSubmission(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Submission> getSubmissionsByStudent(int studentId) {
        String sql = """
            SELECT s.*, u.name AS student_name, a.max_marks, a.title AS assignment_title
            FROM submissions s
            JOIN users u ON s.student_id = u.user_id
            JOIN assignments a ON s.assignment_id = a.assignment_id
            WHERE s.student_id = ?
        """;
        List<Submission> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapSubmission(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // ── Helpers ───────────────────────────────────────────────

    private List<Assignment> queryAssignments(String sql, int param) {
        List<Assignment> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, param);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapAssignment(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private Assignment mapAssignment(ResultSet rs) throws SQLException {
        Assignment a = new Assignment();
        a.setAssignmentId(rs.getInt("assignment_id"));
        a.setCourseId(rs.getInt("course_id"));
        a.setCourseTitle(rs.getString("course_title"));
        a.setTitle(rs.getString("title"));
        a.setDescription(rs.getString("description"));
        a.setDueDate(rs.getString("due_date"));
        a.setMaxMarks(rs.getInt("max_marks"));
        a.setCreatedAt(rs.getString("created_at"));
        return a;
    }

    private Submission mapSubmission(ResultSet rs) throws SQLException {
        Submission s = new Submission();
        s.setSubmissionId(rs.getInt("submission_id"));
        s.setAssignmentId(rs.getInt("assignment_id"));
        s.setAssignmentTitle(rs.getString("assignment_title"));
        s.setStudentId(rs.getInt("student_id"));
        s.setStudentName(rs.getString("student_name"));
        s.setContent(rs.getString("content"));
        s.setMaxMarks(rs.getInt("max_marks"));
        int marks = rs.getInt("marks_obtained");
        s.setMarksObtained(rs.wasNull() ? -1 : marks);
        s.setSubmittedAt(rs.getString("submitted_at"));
        try { s.setFilePath(rs.getString("file_path")); } catch (SQLException e) {}
        try { s.setFileName(rs.getString("file_name")); } catch (SQLException e) {}
        return s;
    }
}
