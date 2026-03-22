package models;

/**
 * Course model — represents a row in the courses table.
 */
public class Course {

    private int    courseId;
    private String title;
    private String description;
    private int    teacherId;
    private String teacherName;   // populated via JOIN, not stored in DB
    private String createdAt;

    public Course() {}

    public Course(int courseId, String title, String description, int teacherId) {
        this.courseId    = courseId;
        this.title       = title;
        this.description = description;
        this.teacherId   = teacherId;
    }

    // --- Getters & Setters ---

    public int    getCourseId()     { return courseId; }
    public String getTitle()        { return title; }
    public String getDescription()  { return description; }
    public int    getTeacherId()    { return teacherId; }
    public String getTeacherName()  { return teacherName; }
    public String getCreatedAt()    { return createdAt; }

    public void setCourseId(int id)         { this.courseId = id; }
    public void setTitle(String title)      { this.title = title; }
    public void setDescription(String desc) { this.description = desc; }
    public void setTeacherId(int id)        { this.teacherId = id; }
    public void setTeacherName(String name) { this.teacherName = name; }
    public void setCreatedAt(String date)   { this.createdAt = date; }

    @Override
    public String toString() {
        return title;
    }
}
