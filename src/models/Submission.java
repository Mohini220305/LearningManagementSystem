package models;

public class Submission {
    private int    submissionId;
    private int    assignmentId;
    private String assignmentTitle;
    private int    studentId;
    private String studentName;
    private String content;
    private int    marksObtained;   // -1 = not graded
    private int    maxMarks;
    private String submittedAt;

    public Submission() { this.marksObtained = -1; }

    public int    getSubmissionId()    { return submissionId; }
    public int    getAssignmentId()    { return assignmentId; }
    public String getAssignmentTitle() { return assignmentTitle; }
    public int    getStudentId()       { return studentId; }
    public String getStudentName()     { return studentName; }
    public String getContent()         { return content; }
    public int    getMarksObtained()   { return marksObtained; }
    public int    getMaxMarks()        { return maxMarks; }
    public String getSubmittedAt()     { return submittedAt; }
    public boolean isGraded()          { return marksObtained >= 0; }
    public String  getGradeDisplay()   { return isGraded() ? marksObtained + "/" + maxMarks : "Pending"; }

    public void setSubmissionId(int id)        { this.submissionId = id; }
    public void setAssignmentId(int id)        { this.assignmentId = id; }
    public void setAssignmentTitle(String t)   { this.assignmentTitle = t; }
    public void setStudentId(int id)           { this.studentId = id; }
    public void setStudentName(String name)    { this.studentName = name; }
    public void setContent(String content)     { this.content = content; }
    public void setMarksObtained(int marks)    { this.marksObtained = marks; }
    public void setMaxMarks(int marks)         { this.maxMarks = marks; }
    public void setSubmittedAt(String date)    { this.submittedAt = date; }
}
