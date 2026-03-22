package models;

public class Assignment {
    private int    assignmentId;
    private int    courseId;
    private String courseTitle;
    private String title;
    private String description;
    private String dueDate;
    private int    maxMarks;
    private String createdAt;

    public Assignment() {}

    public int    getAssignmentId() { return assignmentId; }
    public int    getCourseId()     { return courseId; }
    public String getCourseTitle()  { return courseTitle; }
    public String getTitle()        { return title; }
    public String getDescription()  { return description; }
    public String getDueDate()      { return dueDate; }
    public int    getMaxMarks()     { return maxMarks; }
    public String getCreatedAt()    { return createdAt; }

    public void setAssignmentId(int id)        { this.assignmentId = id; }
    public void setCourseId(int id)            { this.courseId = id; }
    public void setCourseTitle(String t)       { this.courseTitle = t; }
    public void setTitle(String title)         { this.title = title; }
    public void setDescription(String desc)    { this.description = desc; }
    public void setDueDate(String date)        { this.dueDate = date; }
    public void setMaxMarks(int marks)         { this.maxMarks = marks; }
    public void setCreatedAt(String date)      { this.createdAt = date; }

    @Override public String toString() { return title; }
}
