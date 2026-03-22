package models;

import java.util.ArrayList;
import java.util.List;

public class Quiz {
    private int    quizId;
    private int    courseId;
    private String courseTitle;
    private String title;
    private int    totalMarks;
    private String createdAt;
    private List<QuizQuestion> questions = new ArrayList<>();

    public Quiz() {}

    public int    getQuizId()      { return quizId; }
    public int    getCourseId()    { return courseId; }
    public String getCourseTitle() { return courseTitle; }
    public String getTitle()       { return title; }
    public int    getTotalMarks()  { return totalMarks; }
    public String getCreatedAt()   { return createdAt; }
    public List<QuizQuestion> getQuestions() { return questions; }

    public void setQuizId(int id)            { this.quizId = id; }
    public void setCourseId(int id)          { this.courseId = id; }
    public void setCourseTitle(String t)     { this.courseTitle = t; }
    public void setTitle(String title)       { this.title = title; }
    public void setTotalMarks(int marks)     { this.totalMarks = marks; }
    public void setCreatedAt(String date)    { this.createdAt = date; }
    public void setQuestions(List<QuizQuestion> q) { this.questions = q; }

    @Override public String toString() { return title; }
}
