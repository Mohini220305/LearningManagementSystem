package dao;

import database.DatabaseManager;
import models.Course;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CourseDAO
 * All database operations for courses and enrollments.
 *
 * Methods:
 *   createCourse(course)              → boolean
 *   getAllCourses()                    → List<Course>
 *   getCoursesByTeacher(teacherId)    → List<Course>
 *   getCoursesByStudent(studentId)    → List<Course>  (enrolled)
 *   getCourseById(courseId)           → Course or null
 *   updateCourse(course)              → boolean
 *   deleteCourse(courseId)            → boolean
 *   enrollStudent(studentId, courseId)→ boolean
 *   unenrollStudent(studentId, courseId) → boolean
 *   isEnrolled(studentId, courseId)   → boolean
 */
public class CourseDAO {

    private final Connection conn;

    public CourseDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    /** Creates a new course. Returns true on success. */
    public boolean createCourse(Course course) {
        String sql = "INSERT INTO courses (title, description, teacher_id) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, course.getTitle());
            ps.setString(2, course.getDescription());
            ps.setInt(3, course.getTeacherId());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[CourseDAO] createCourse error: " + e.getMessage());
            return false;
        }
    }

    /** Returns all courses with teacher name joined */
    public List<Course> getAllCourses() {
        String sql = """
            SELECT c.*, u.name AS teacher_name
            FROM courses c
            JOIN users u ON c.teacher_id = u.user_id
            ORDER BY c.title
        """;
        return queryCourses(sql);
    }

    /** Returns courses assigned to a specific teacher */
    public List<Course> getCoursesByTeacher(int teacherId) {
        String sql = """
            SELECT c.*, u.name AS teacher_name
            FROM courses c
            JOIN users u ON c.teacher_id = u.user_id
            WHERE c.teacher_id = ?
            ORDER BY c.title
        """;
        List<Course> courses = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) courses.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[CourseDAO] getCoursesByTeacher error: " + e.getMessage());
        }
        return courses;
    }

    /** Returns courses a student is enrolled in */
    public List<Course> getCoursesByStudent(int studentId) {
        String sql = """
            SELECT c.*, u.name AS teacher_name
            FROM courses c
            JOIN users u ON c.teacher_id = u.user_id
            JOIN enrollments e ON e.course_id = c.course_id
            WHERE e.student_id = ?
            ORDER BY c.title
        """;
        List<Course> courses = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) courses.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[CourseDAO] getCoursesByStudent error: " + e.getMessage());
        }
        return courses;
    }

    /** Returns a single course by ID, or null */
    public Course getCourseById(int courseId) {
        String sql = """
            SELECT c.*, u.name AS teacher_name
            FROM courses c
            JOIN users u ON c.teacher_id = u.user_id
            WHERE c.course_id = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            System.err.println("[CourseDAO] getCourseById error: " + e.getMessage());
        }
        return null;
    }

    /** Updates a course's title, description, and teacher */
    public boolean updateCourse(Course course) {
        String sql = "UPDATE courses SET title = ?, description = ?, teacher_id = ? WHERE course_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, course.getTitle());
            ps.setString(2, course.getDescription());
            ps.setInt(3, course.getTeacherId());
            ps.setInt(4, course.getCourseId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[CourseDAO] updateCourse error: " + e.getMessage());
            return false;
        }
    }

    /** Deletes a course (cascades to enrollments, notes, assignments, quizzes) */
    public boolean deleteCourse(int courseId) {
        String sql = "DELETE FROM courses WHERE course_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[CourseDAO] deleteCourse error: " + e.getMessage());
            return false;
        }
    }

    /** Enrolls a student in a course. Returns false if already enrolled. */
    public boolean enrollStudent(int studentId, int courseId) {
        String sql = "INSERT INTO enrollments (student_id, course_id) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE")) {
                System.err.println("[CourseDAO] Student already enrolled.");
            } else {
                System.err.println("[CourseDAO] enrollStudent error: " + e.getMessage());
            }
            return false;
        }
    }

    /** Removes a student from a course */
    public boolean unenrollStudent(int studentId, int courseId) {
        String sql = "DELETE FROM enrollments WHERE student_id = ? AND course_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[CourseDAO] unenrollStudent error: " + e.getMessage());
            return false;
        }
    }

    /** Returns true if the student is enrolled in the course */
    public boolean isEnrolled(int studentId, int courseId) {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND course_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ResultSet rs = ps.executeQuery();
            return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("[CourseDAO] isEnrolled error: " + e.getMessage());
            return false;
        }
    }

    // ---- Private helpers ----

    private List<Course> queryCourses(String sql) {
        List<Course> courses = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) courses.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[CourseDAO] query error: " + e.getMessage());
        }
        return courses;
    }

    private Course mapRow(ResultSet rs) throws SQLException {
        Course c = new Course();
        c.setCourseId(rs.getInt("course_id"));
        c.setTitle(rs.getString("title"));
        c.setDescription(rs.getString("description"));
        c.setTeacherId(rs.getInt("teacher_id"));
        c.setTeacherName(rs.getString("teacher_name"));
        c.setCreatedAt(rs.getString("created_at"));
        return c;
    }
}
