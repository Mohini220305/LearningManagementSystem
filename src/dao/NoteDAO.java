package dao;

import database.DatabaseManager;
import models.Note;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NoteDAO {
    private final Connection conn;

    public NoteDAO() { this.conn = DatabaseManager.getInstance().getConnection(); }

    public boolean addNote(Note note) {
        String sql = "INSERT INTO notes (course_id, title, content, file_path) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, note.getCourseId());
            ps.setString(2, note.getTitle());
            ps.setString(3, note.getContent());
            ps.setString(4, note.getFilePath());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Note> getNotesByCourse(int courseId) {
        String sql = """
            SELECT n.*, c.title AS course_title
            FROM notes n JOIN courses c ON n.course_id = c.course_id
            WHERE n.course_id = ? ORDER BY n.uploaded_at DESC
        """;
        List<Note> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Note> getNotesByTeacher(int teacherId) {
        String sql = """
            SELECT n.*, c.title AS course_title
            FROM notes n JOIN courses c ON n.course_id = c.course_id
            WHERE c.teacher_id = ? ORDER BY n.uploaded_at DESC
        """;
        List<Note> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean deleteNote(int noteId) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM notes WHERE note_id = ?")) {
            ps.setInt(1, noteId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Note mapRow(ResultSet rs) throws SQLException {
        Note n = new Note();
        n.setNoteId(rs.getInt("note_id"));
        n.setCourseId(rs.getInt("course_id"));
        n.setCourseTitle(rs.getString("course_title"));
        n.setTitle(rs.getString("title"));
        n.setContent(rs.getString("content"));
        n.setFilePath(rs.getString("file_path"));
        n.setUploadedAt(rs.getString("uploaded_at"));
        return n;
    }
}
