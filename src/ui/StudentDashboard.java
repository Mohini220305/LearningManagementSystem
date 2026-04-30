package ui;

import dao.*;
import models.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.ArrayList;

// Student Dashboard
public class StudentDashboard extends JFrame {

    private User currentUser;
    private CourseDAO courseDAO = new CourseDAO();
    private NoteDAO noteDAO = new NoteDAO();
    private AssignmentDAO assignmentDAO = new AssignmentDAO();
    private QuizDAO quizDAO = new QuizDAO();

    private DefaultTableModel enrolledModel;
    private DefaultTableModel browseModel;
    private DefaultTableModel noteModel;
    private DefaultTableModel assignmentModel;
    private DefaultTableModel quizModel;

    public StudentDashboard(User user) {
        this.currentUser = user;

        setTitle("LMS - Student Dashboard");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // top bar
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(30, 78, 121));
        topPanel.setPreferredSize(new Dimension(0, 45));

        JLabel welcomeLabel = new JLabel("  Welcome, " + user.getName() + "  |  Role: STUDENT");
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        topPanel.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(170, 50, 40));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });
        JPanel lp = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        lp.setOpaque(false);
        lp.add(logoutBtn);
        topPanel.add(lp, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.PLAIN, 13));
        tabs.addTab("My Courses", buildMyCoursesTab());
        tabs.addTab("Browse Courses", buildBrowseTab());
        tabs.addTab("Notes", buildNotesTab());
        tabs.addTab("Assignments", buildAssignmentsTab());
        tabs.addTab("Quizzes", buildQuizzesTab());
        tabs.addTab("My Progress", buildProgressTab());
        add(tabs, BorderLayout.CENTER);
    }

    // ── My Courses Tab ────────────────────────────────────────
    private JPanel buildMyCoursesTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 248, 252));

        String[] cols = {"ID", "Course Title", "Teacher", "Enrolled On"};
        enrolledModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        loadEnrolledCourses();
        JTable table = new JTable(enrolledModel);
        table.setRowHeight(25);
        table.getTableHeader().setBackground(new Color(200, 220, 240));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnPanel.setOpaque(false);
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFocusPainted(false);
        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { loadEnrolledCourses(); }
        });
        JLabel hint = new JLabel("  Go to 'Browse Courses' tab to enroll in new courses.");
        hint.setFont(new Font("Arial", Font.ITALIC, 11));
        hint.setForeground(Color.GRAY);
        btnPanel.add(refreshBtn);
        btnPanel.add(hint);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadEnrolledCourses() {
        enrolledModel.setRowCount(0);
        List<Course> courses = courseDAO.getCoursesByStudent(currentUser.getUserId());
        for (Course c : courses) {
            enrolledModel.addRow(new Object[]{c.getCourseId(), c.getTitle(), c.getTeacherName(), c.getCreatedAt()});
        }
    }

    // ── Browse Courses Tab ────────────────────────────────────
    private JPanel buildBrowseTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 248, 252));

        String[] cols = {"ID", "Title", "Teacher", "Enrolled?"};
        browseModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        loadAllCourses();
        JTable browseTable = new JTable(browseModel);
        browseTable.setRowHeight(25);
        browseTable.getTableHeader().setBackground(new Color(200, 220, 240));
        panel.add(new JScrollPane(browseTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnPanel.setOpaque(false);

        JButton enrollBtn = new JButton("Enroll in Selected Course");
        enrollBtn.setBackground(new Color(39, 174, 96));
        enrollBtn.setForeground(Color.WHITE);
        enrollBtn.setFocusPainted(false);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFocusPainted(false);

        btnPanel.add(enrollBtn);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        enrollBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = browseTable.getSelectedRow();
                if (row == -1) { JOptionPane.showMessageDialog(StudentDashboard.this, "Select a course first."); return; }
                int courseId = (int) browseModel.getValueAt(row, 0);
                String title = (String) browseModel.getValueAt(row, 1);
                String enrolled = (String) browseModel.getValueAt(row, 3);
                if (enrolled.equals("Yes")) {
                    JOptionPane.showMessageDialog(StudentDashboard.this, "You are already enrolled in this course.");
                    return;
                }
                if (courseDAO.enrollStudent(currentUser.getUserId(), courseId)) {
                    JOptionPane.showMessageDialog(StudentDashboard.this, "Enrolled in '" + title + "' successfully!");
                    loadAllCourses();
                    loadEnrolledCourses();
                } else {
                    JOptionPane.showMessageDialog(StudentDashboard.this, "Enrollment failed.");
                }
            }
        });

        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { loadAllCourses(); }
        });

        return panel;
    }

    private void loadAllCourses() {
        browseModel.setRowCount(0);
        List<Course> courses = courseDAO.getAllCourses();
        for (Course c : courses) {
            boolean isEnrolled = courseDAO.isEnrolled(currentUser.getUserId(), c.getCourseId());
            browseModel.addRow(new Object[]{c.getCourseId(), c.getTitle(), c.getTeacherName(), isEnrolled ? "Yes" : "No"});
        }
    }

    // ── Notes Tab ─────────────────────────────────────────────
    private JPanel buildNotesTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 248, 252));

        String[] cols = {"Course", "Title", "Uploaded At"};
        noteModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        // collect all notes from enrolled courses
        final List<Note> allNotes = new ArrayList<>();
        List<Course> enrolled = courseDAO.getCoursesByStudent(currentUser.getUserId());
        for (Course c : enrolled) {
            List<Note> notes = noteDAO.getNotesByCourse(c.getCourseId());
            allNotes.addAll(notes);
        }
        for (Note n : allNotes) {
            noteModel.addRow(new Object[]{n.getCourseTitle(), n.getTitle(), n.getUploadedAt()});
        }

        JTable noteTable = new JTable(noteModel);
        noteTable.setRowHeight(25);
        noteTable.getTableHeader().setBackground(new Color(200, 220, 240));
        panel.add(new JScrollPane(noteTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnPanel.setOpaque(false);

        JButton viewBtn = new JButton("View Note Content");
        viewBtn.setBackground(new Color(46, 117, 182));
        viewBtn.setForeground(Color.WHITE);
        viewBtn.setFocusPainted(false);

        btnPanel.add(viewBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        viewBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = noteTable.getSelectedRow();
                if (row == -1) { JOptionPane.showMessageDialog(StudentDashboard.this, "Select a note first."); return; }
                if (row < allNotes.size()) {
                    Note n = allNotes.get(row);
                    JTextArea area = new JTextArea(n.getContent() == null ? "(No content)" : n.getContent());
                    area.setEditable(false);
                    area.setLineWrap(true);
                    area.setWrapStyleWord(true);
                    area.setFont(new Font("Arial", Font.PLAIN, 13));
                    area.setPreferredSize(new Dimension(400, 250));
                    JOptionPane.showMessageDialog(StudentDashboard.this,
                        new JScrollPane(area), "Note: " + n.getTitle(), JOptionPane.PLAIN_MESSAGE);
                }
            }
        });

        return panel;
    }

    // ── Assignments Tab ───────────────────────────────────────
    private JPanel buildAssignmentsTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 248, 252));

        String[] cols = {"ID", "Course", "Assignment", "Due Date", "Max Marks", "My Status", "My Marks"};
        assignmentModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        loadAssignments();
        JTable assignmentTable = new JTable(assignmentModel);
        assignmentTable.setRowHeight(25);
        assignmentTable.getTableHeader().setBackground(new Color(200, 220, 240));
        panel.add(new JScrollPane(assignmentTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnPanel.setOpaque(false);

        JButton submitBtn = new JButton("Submit Assignment");
        submitBtn.setBackground(new Color(39, 174, 96));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFocusPainted(false);

        btnPanel.add(submitBtn);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        submitBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = assignmentTable.getSelectedRow();
                if (row == -1) { JOptionPane.showMessageDialog(StudentDashboard.this, "Select an assignment first."); return; }
                int assignmentId = (int) assignmentModel.getValueAt(row, 0);
                String title = (String) assignmentModel.getValueAt(row, 2);
                showSubmitDialog(assignmentId, title);
                loadAssignments();
            }
        });

        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { loadAssignments(); }
        });

        return panel;
    }

    private void loadAssignments() {
        assignmentModel.setRowCount(0);
        List<Assignment> list = assignmentDAO.getAssignmentsByStudent(currentUser.getUserId());
        for (Assignment a : list) {
            Submission sub = assignmentDAO.getStudentSubmission(a.getAssignmentId(), currentUser.getUserId());
            String status = sub != null ? "Submitted" : "Not Submitted";
            String marks  = sub != null ? sub.getGradeDisplay() : "-";
            assignmentModel.addRow(new Object[]{a.getAssignmentId(), a.getCourseTitle(), a.getTitle(), a.getDueDate(), a.getMaxMarks(), status, marks});
        }
    }

    private void showSubmitDialog(int assignmentId, String title) {
        // Build a proper JDialog so we can have a file chooser button
        JDialog dialog = new JDialog(this, "Submit Assignment: " + title, true);
        dialog.setSize(500, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(5, 5));

        // Check for existing submission
        Submission existing = assignmentDAO.getStudentSubmission(assignmentId, currentUser.getUserId());

        // Answer text area
        JTextArea answerArea = new JTextArea(6, 35);
        answerArea.setLineWrap(true);
        answerArea.setWrapStyleWord(true);
        answerArea.setFont(new Font("Arial", Font.PLAIN, 13));
        if (existing != null && existing.getContent() != null) {
            answerArea.setText(existing.getContent());
        }

        // File chooser section
        final java.io.File[] selectedFile = {null};
        JLabel fileLabel = new JLabel("No file selected");
        fileLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        fileLabel.setForeground(Color.GRAY);

        // Show previously attached file if exists
        if (existing != null && existing.getFileName() != null) {
            fileLabel.setText("Previously attached: " + existing.getFileName());
            fileLabel.setForeground(new Color(30, 78, 121));
        }

        JButton chooseFileBtn = new JButton("Attach PDF");
        chooseFileBtn.setBackground(new Color(46, 117, 182));
        chooseFileBtn.setForeground(Color.WHITE);
        chooseFileBtn.setFocusPainted(false);
        chooseFileBtn.setFont(new Font("Arial", Font.PLAIN, 11));

        JButton clearFileBtn = new JButton("Remove File");
        clearFileBtn.setFocusPainted(false);
        clearFileBtn.setFont(new Font("Arial", Font.PLAIN, 11));

        chooseFileBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                // PDF files only
                chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Files (*.pdf)", "pdf"));
                chooser.setAcceptAllFileFilterUsed(false);
                chooser.setDialogTitle("Select PDF File to Attach");
                int result = chooser.showOpenDialog(dialog);
                if (result == JFileChooser.APPROVE_OPTION) {
                    java.io.File file = chooser.getSelectedFile();
                    // Double-check extension
                    if (!file.getName().toLowerCase().endsWith(".pdf")) {
                        JOptionPane.showMessageDialog(dialog, "Only PDF files are allowed.");
                        return;
                    }
                    selectedFile[0] = file;
                    fileLabel.setText("Attached: " + file.getName());
                    fileLabel.setForeground(new Color(39, 174, 96));
                }
            }
        });

        clearFileBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                selectedFile[0] = null;
                fileLabel.setText("No file selected");
                fileLabel.setForeground(Color.GRAY);
            }
        });

        // Layout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        JLabel titleLabel = new JLabel("Your answer for: " + title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 12));
        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(new JScrollPane(answerArea), BorderLayout.CENTER);

        JPanel filePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filePanel.setBorder(BorderFactory.createTitledBorder("Attach File (optional — PDF only)"));
        filePanel.add(chooseFileBtn);
        filePanel.add(clearFileBtn);
        filePanel.add(fileLabel);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton submitBtn2 = new JButton(existing != null ? "Update Submission" : "Submit");
        submitBtn2.setBackground(new Color(39, 174, 96));
        submitBtn2.setForeground(Color.WHITE);
        submitBtn2.setFocusPainted(false);
        submitBtn2.setFont(new Font("Arial", Font.BOLD, 12));
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFocusPainted(false);
        btnPanel.add(cancelBtn);
        btnPanel.add(submitBtn2);

        dialog.add(topPanel, BorderLayout.CENTER);
        dialog.add(filePanel, BorderLayout.SOUTH);

        JPanel southWrapper = new JPanel(new BorderLayout());
        southWrapper.add(filePanel, BorderLayout.CENTER);
        southWrapper.add(btnPanel, BorderLayout.SOUTH);
        dialog.add(southWrapper, BorderLayout.SOUTH);

        cancelBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { dialog.dispose(); }
        });

        submitBtn2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String answer = answerArea.getText().trim();
                // Either written answer or file is required
                if (answer.isEmpty() && selectedFile[0] == null
                        && (existing == null || existing.getFileName() == null)) {
                    JOptionPane.showMessageDialog(dialog, "Please write an answer or attach a PDF file.");
                    return;
                }
                Submission s = new Submission();
                s.setAssignmentId(assignmentId);
                s.setStudentId(currentUser.getUserId());
                s.setContent(answer);

                // Handle file attachment
                if (selectedFile[0] != null) {
                    s.setFilePath(selectedFile[0].getAbsolutePath());
                    s.setFileName(selectedFile[0].getName());
                } else if (existing != null) {
                    // Keep old file if not changed
                    s.setFilePath(existing.getFilePath());
                    s.setFileName(existing.getFileName());
                }

                if (assignmentDAO.submitAssignment(s)) {
                    String fileMsg = s.getFileName() != null ? "\nFile attached: " + s.getFileName() : "";
                    JOptionPane.showMessageDialog(dialog, "Assignment submitted successfully!" + fileMsg);
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Submission failed. Please try again.");
                }
            }
        });

        dialog.setVisible(true);
    }

    // ── Quizzes Tab ───────────────────────────────────────────
    private JPanel buildQuizzesTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 248, 252));

        String[] cols = {"ID", "Course", "Quiz Title", "Total Marks", "My Score", "Status"};
        quizModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        loadQuizzes();
        JTable quizTable = new JTable(quizModel);
        quizTable.setRowHeight(25);
        quizTable.getTableHeader().setBackground(new Color(200, 220, 240));
        panel.add(new JScrollPane(quizTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnPanel.setOpaque(false);

        JButton attemptBtn = new JButton("Attempt Quiz");
        attemptBtn.setBackground(new Color(39, 174, 96));
        attemptBtn.setForeground(Color.WHITE);
        attemptBtn.setFocusPainted(false);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFocusPainted(false);

        btnPanel.add(attemptBtn);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        attemptBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = quizTable.getSelectedRow();
                if (row == -1) { JOptionPane.showMessageDialog(StudentDashboard.this, "Select a quiz first."); return; }
                String status = (String) quizModel.getValueAt(row, 5);
                if (status.equals("Completed")) {
                    JOptionPane.showMessageDialog(StudentDashboard.this, "You have already attempted this quiz.");
                    return;
                }
                int quizId = (int) quizModel.getValueAt(row, 0);
                String quizTitle = (String) quizModel.getValueAt(row, 2);
                startQuiz(quizId, quizTitle);
                loadQuizzes();
            }
        });

        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { loadQuizzes(); }
        });

        return panel;
    }

    private void loadQuizzes() {
        quizModel.setRowCount(0);
        List<Quiz> quizzes = quizDAO.getQuizzesByStudent(currentUser.getUserId());
        for (Quiz q : quizzes) {
            QuizAttempt attempt = quizDAO.getAttempt(q.getQuizId(), currentUser.getUserId());
            String score = attempt != null ? attempt.getScoreDisplay() : "-";
            String status = attempt != null ? "Completed" : "Not Attempted";
            quizModel.addRow(new Object[]{q.getQuizId(), q.getCourseTitle(), q.getTitle(), q.getTotalMarks(), score, status});
        }
    }

    private void startQuiz(int quizId, String quizTitle) {
        List<QuizQuestion> questions = quizDAO.getQuestions(quizId);
        if (questions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "This quiz has no questions yet.");
            return;
        }

        // build quiz window
        JDialog quizDialog = new JDialog(this, "Quiz: " + quizTitle, true);
        quizDialog.setSize(520, 500);
        quizDialog.setLocationRelativeTo(this);
        quizDialog.setLayout(new BorderLayout(5, 5));

        JPanel questionsPanel = new JPanel();
        questionsPanel.setLayout(new BoxLayout(questionsPanel, BoxLayout.Y_AXIS));
        questionsPanel.setBackground(Color.WHITE);
        questionsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // one button group per question to store answers
        ArrayList<ButtonGroup> groups = new ArrayList<>();

        for (int i = 0; i < questions.size(); i++) {
            QuizQuestion q = questions.get(i);

            JPanel qBlock = new JPanel();
            qBlock.setLayout(new BoxLayout(qBlock, BoxLayout.Y_AXIS));
            qBlock.setBackground(Color.WHITE);
            qBlock.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 210, 225)),
                BorderFactory.createEmptyBorder(8, 0, 8, 0)
            ));

            JLabel qLabel = new JLabel("<html><b>Q" + (i + 1) + ". " + q.getQuestionText() + "</b> (" + q.getMarks() + " mark)</html>");
            qLabel.setFont(new Font("Arial", Font.PLAIN, 13));
            qLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            qBlock.add(qLabel);
            qBlock.add(Box.createVerticalStrut(5));

            ButtonGroup bg = new ButtonGroup();
            String[] options = {"A", "B", "C", "D"};
            String[] optTexts = {q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD()};

            for (int j = 0; j < 4; j++) {
                JRadioButton rb = new JRadioButton(options[j] + ". " + optTexts[j]);
                rb.setFont(new Font("Arial", Font.PLAIN, 12));
                rb.setBackground(Color.WHITE);
                rb.setActionCommand(options[j]);
                rb.setAlignmentX(Component.LEFT_ALIGNMENT);
                bg.add(rb);
                qBlock.add(rb);
            }
            groups.add(bg);
            questionsPanel.add(qBlock);
        }

        JScrollPane scrollPane = new JScrollPane(questionsPanel);
        quizDialog.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        JButton submitQuizBtn = new JButton("Submit Quiz");
        submitQuizBtn.setBackground(new Color(46, 117, 182));
        submitQuizBtn.setForeground(Color.WHITE);
        submitQuizBtn.setFocusPainted(false);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFocusPainted(false);

        bottomPanel.add(cancelBtn);
        bottomPanel.add(submitQuizBtn);
        quizDialog.add(bottomPanel, BorderLayout.SOUTH);

        cancelBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { quizDialog.dispose(); }
        });

        submitQuizBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // check all questions answered
                for (int i = 0; i < groups.size(); i++) {
                    if (groups.get(i).getSelection() == null) {
                        JOptionPane.showMessageDialog(quizDialog, "Please answer question " + (i + 1) + " before submitting.");
                        return;
                    }
                }

                // calculate score
                int score = 0;
                for (int i = 0; i < questions.size(); i++) {
                    String selected = groups.get(i).getSelection().getActionCommand();
                    if (selected.equals(questions.get(i).getCorrectOption())) {
                        score += questions.get(i).getMarks();
                    }
                }

                int totalMarks = 0;
                for (QuizQuestion q : questions) totalMarks += q.getMarks();

                quizDAO.saveAttempt(quizId, currentUser.getUserId(), score);
                quizDialog.dispose();

                JOptionPane.showMessageDialog(StudentDashboard.this,
                    "Quiz submitted!\nYour Score: " + score + " / " + totalMarks,
                    "Quiz Result", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        quizDialog.setVisible(true);
    }

    // ── Progress Tab ──────────────────────────────────────────
    private JPanel buildProgressTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 248, 252));

        JTabbedPane innerTabs = new JTabbedPane();

        // assignment marks
        String[] aCols = {"Assignment", "Submitted At", "Marks", "Status"};
        DefaultTableModel aModel = new DefaultTableModel(aCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        try {
            List<Submission> subs = assignmentDAO.getSubmissionsByStudent(currentUser.getUserId());
            for (Submission s : subs) {
                aModel.addRow(new Object[]{s.getAssignmentTitle(), s.getSubmittedAt(), s.getGradeDisplay(), s.isGraded() ? "Graded" : "Pending"});
            }
        } catch (Exception e) { e.printStackTrace(); }
        JTable aTable = new JTable(aModel);
        aTable.setRowHeight(25);
        aTable.getTableHeader().setBackground(new Color(200, 220, 240));
        innerTabs.addTab("Assignment Marks", new JScrollPane(aTable));

        // quiz scores
        String[] qCols = {"Quiz", "Score", "Date"};
        DefaultTableModel qModel = new DefaultTableModel(qCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        try {
            List<QuizAttempt> attempts = quizDAO.getAttemptsByStudent(currentUser.getUserId());
            for (QuizAttempt a : attempts) {
                qModel.addRow(new Object[]{a.getQuizTitle(), a.getScoreDisplay(), a.getAttemptedAt()});
            }
        } catch (Exception e) { e.printStackTrace(); }
        JTable qTable = new JTable(qModel);
        qTable.setRowHeight(25);
        qTable.getTableHeader().setBackground(new Color(200, 220, 240));
        innerTabs.addTab("Quiz Scores", new JScrollPane(qTable));

        // simple summary
        JPanel summaryPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        summaryPanel.setBackground(new Color(245, 248, 252));

        try {
            int enrolledCount = courseDAO.getCoursesByStudent(currentUser.getUserId()).size();
            List<Submission> mySubs = assignmentDAO.getSubmissionsByStudent(currentUser.getUserId());
            List<QuizAttempt> myAttempts = quizDAO.getAttemptsByStudent(currentUser.getUserId());

            int gradedCount = 0;
            double totalPct = 0;
            for (Submission s : mySubs) {
                if (s.isGraded()) {
                    gradedCount++;
                    totalPct += (double) s.getMarksObtained() / s.getMaxMarks() * 100;
                }
            }
            String avgAssign = gradedCount > 0 ? String.format("%.1f%%", totalPct / gradedCount) : "N/A";

            double quizTotal = 0;
            for (QuizAttempt a : myAttempts) {
                quizTotal += (double) a.getScore() / a.getTotalMarks() * 100;
            }
            String avgQuiz = !myAttempts.isEmpty() ? String.format("%.1f%%", quizTotal / myAttempts.size()) : "N/A";

            summaryPanel.add(makeSummaryCard("Enrolled Courses", String.valueOf(enrolledCount), new Color(46, 117, 182)));
            summaryPanel.add(makeSummaryCard("Assignments Submitted", String.valueOf(mySubs.size()), new Color(39, 174, 96)));
            summaryPanel.add(makeSummaryCard("Avg Assignment Score", avgAssign, new Color(155, 89, 182)));
            summaryPanel.add(makeSummaryCard("Avg Quiz Score", avgQuiz, new Color(243, 156, 18)));
        } catch (Exception e) {
            e.printStackTrace();
        }
        innerTabs.addTab("Summary", summaryPanel);

        panel.add(innerTabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel makeSummaryCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 210, 225)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 26));
        valueLabel.setForeground(color);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        titleLabel.setForeground(Color.GRAY);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(titleLabel, BorderLayout.SOUTH);
        return card;
    }
}
