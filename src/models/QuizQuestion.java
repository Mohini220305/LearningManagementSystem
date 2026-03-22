package models;

public class QuizQuestion {
    private int    questionId;
    private int    quizId;
    private String questionText;
    private String optionA, optionB, optionC, optionD;
    private String correctOption;  // "A", "B", "C", or "D"
    private int    marks;

    public QuizQuestion() { this.marks = 1; }

    public int    getQuestionId()    { return questionId; }
    public int    getQuizId()        { return quizId; }
    public String getQuestionText()  { return questionText; }
    public String getOptionA()       { return optionA; }
    public String getOptionB()       { return optionB; }
    public String getOptionC()       { return optionC; }
    public String getOptionD()       { return optionD; }
    public String getCorrectOption() { return correctOption; }
    public int    getMarks()         { return marks; }

    public void setQuestionId(int id)         { this.questionId = id; }
    public void setQuizId(int id)             { this.quizId = id; }
    public void setQuestionText(String text)  { this.questionText = text; }
    public void setOptionA(String a)          { this.optionA = a; }
    public void setOptionB(String b)          { this.optionB = b; }
    public void setOptionC(String c)          { this.optionC = c; }
    public void setOptionD(String d)          { this.optionD = d; }
    public void setCorrectOption(String opt)  { this.correctOption = opt; }
    public void setMarks(int marks)           { this.marks = marks; }

    public String getOption(String letter) {
        return switch (letter) {
            case "A" -> optionA;
            case "B" -> optionB;
            case "C" -> optionC;
            case "D" -> optionD;
            default  -> "";
        };
    }
}
