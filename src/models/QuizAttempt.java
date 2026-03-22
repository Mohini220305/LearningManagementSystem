package models;

public class QuizAttempt {
    private int    attemptId;
    private int    quizId;
    private String quizTitle;
    private int    studentId;
    private String studentName;
    private int    score;
    private int    totalMarks;
    private String attemptedAt;

    public QuizAttempt() {}

    public int    getAttemptId()   { return attemptId; }
    public int    getQuizId()      { return quizId; }
    public String getQuizTitle()   { return quizTitle; }
    public int    getStudentId()   { return studentId; }
    public String getStudentName() { return studentName; }
    public int    getScore()       { return score; }
    public int    getTotalMarks()  { return totalMarks; }
    public String getAttemptedAt() { return attemptedAt; }
    public String getScoreDisplay(){ return score + "/" + totalMarks; }

    public void setAttemptId(int id)       { this.attemptId = id; }
    public void setQuizId(int id)          { this.quizId = id; }
    public void setQuizTitle(String t)     { this.quizTitle = t; }
    public void setStudentId(int id)       { this.studentId = id; }
    public void setStudentName(String n)   { this.studentName = n; }
    public void setScore(int score)        { this.score = score; }
    public void setTotalMarks(int marks)   { this.totalMarks = marks; }
    public void setAttemptedAt(String d)   { this.attemptedAt = d; }
}
