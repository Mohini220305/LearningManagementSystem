Online Learning Management System
Team: JAVA-IV-T193
Course: TCS-403 Programming in Java
University: Graphic Era University, Dehradun

=== SETUP INSTRUCTIONS ===

1. Download sqlite-jdbc-3.51.2.0.jar and place it in the lib/ folder

2. Open IntelliJ IDEA:
   - File > Open > select this folder (LMS_Final)
   - File > Project Structure > Libraries > + > Java > select lib/sqlite-jdbc-3.51.2.0.jar
   - Mark src/ as Sources Root (right click > Mark Directory as > Sources Root)

3. Run Main.java

=== DEFAULT LOGIN ===
Admin:   admin@lms.com   / admin123

=== PROJECT STRUCTURE ===
src/
  Main.java                  - entry point
  database/
    DatabaseManager.java     - SQLite connection, creates all tables
  models/
    User.java                - user data
    Course.java              - course data
    Note.java                - note data
    Assignment.java          - assignment data
    Submission.java          - student submission
    Quiz.java                - quiz data
    QuizQuestion.java        - MCQ question
    QuizAttempt.java         - student attempt/score
  dao/
    UserDAO.java             - user database operations
    CourseDAO.java           - course + enrollment operations
    NoteDAO.java             - notes operations
    AssignmentDAO.java       - assignment + submission + grading
    QuizDAO.java             - quiz + questions + attempts
  ui/
    LoginFrame.java          - login screen
    AdminDashboard.java      - admin panel (users, courses)
    TeacherDashboard.java    - teacher panel (courses, notes, assignments, quizzes, performance)
    StudentDashboard.java    - student panel (enroll, notes, submit, quiz, progress)
lib/
  sqlite-jdbc-3.51.2.0.jar  - SQLite driver (download separately)

=== HOW TO TEST ===
1. Login as Admin -> Add a Teacher account and a Student account
2. Login as Teacher -> Create a course -> Add notes -> Create assignment -> Create quiz
3. Login as Student -> Browse courses -> Enroll -> View notes -> Submit assignment -> Attempt quiz -> Check My Progress
