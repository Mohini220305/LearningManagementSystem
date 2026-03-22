package models;

public class Note {
    private int    noteId;
    private int    courseId;
    private String courseTitle;
    private String title;
    private String content;
    private String filePath;
    private String uploadedAt;

    public Note() {}

    public int    getNoteId()      { return noteId; }
    public int    getCourseId()    { return courseId; }
    public String getCourseTitle() { return courseTitle; }
    public String getTitle()       { return title; }
    public String getContent()     { return content; }
    public String getFilePath()    { return filePath; }
    public String getUploadedAt()  { return uploadedAt; }

    public void setNoteId(int id)           { this.noteId = id; }
    public void setCourseId(int id)         { this.courseId = id; }
    public void setCourseTitle(String t)    { this.courseTitle = t; }
    public void setTitle(String title)      { this.title = title; }
    public void setContent(String content)  { this.content = content; }
    public void setFilePath(String path)    { this.filePath = path; }
    public void setUploadedAt(String date)  { this.uploadedAt = date; }

    @Override public String toString() { return title; }
}
