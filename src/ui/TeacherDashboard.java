package ui;

import dao.*;
import models.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.ArrayList;

// Teacher Dashboard
public class TeacherDashboard extends JFrame {

    private User currentUser;
    private CourseDAO courseDAO = new CourseDAO();
    private NoteDAO noteDAO = new NoteDAO();
    private AssignmentDAO assignmentDAO = new AssignmentDAO();
    private QuizDAO quizDAO = new QuizDAO();

    // table models - declared here so we can refresh them
    private DefaultTableModel courseModel;
    private DefaultTableModel noteModel;
    private DefaultTableModel assignmentModel;
    private DefaultTableModel quizModel;
    private DefaultTableModel submissionModel;
    private DefaultTableModel perfModel;

    public TeacherDashboard(User user) {
        this.currentUser = user;

        setTitle("LMS - Teacher Dashboard");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // top bar
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(30, 78, 121));
        topPanel.setPreferredSize(new Dimension(0, 45));

        JLabel welcomeLabel = new JLabel("  Welcome, " + user.getName() + "  |  Role: TEACHER");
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
        tabs.addTab("My Courses", buildCoursesTab());
        tabs.addTab("Notes", buildNotesTab());
        tabs.addTab("Assignments", buildAssignmentsTab());
        tabs.addTab("Quizzes", buildQuizzesTab());
        tabs.addTab("Performance", buildPerformanceTab());
        add(tabs, BorderLayout.CENTER);
    }

    // ── My Courses Tab ────────────────────────────────────────
    private JPanel buildCoursesTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 248, 252));

        String[] cols = {"ID", "Title", "Description", "Created"};
        courseModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        loadCourses();
        JTable table = new JTable(courseModel);
        table.setRowHeight(25);
        table.getTableHeader().setBackground(new Color(200, 220, 240));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnPanel.setOpaque(false);

        JButton addBtn = new JButton("+ Add Course");
        addBtn.setBackground(new Color(39, 174, 96));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.setBackground(new Color(192, 57, 43));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFocusPainted(false);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFocusPainted(false);

        btnPanel.add(addBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JTextField titleField = new JTextField();
                JTextField descField = new JTextField();
                JPanel form = new JPanel(new GridLayout(2, 2, 5, 8));
                form.add(new JLabel("Title:")); form.add(titleField);
                form.add(new JLabel("Description:")); form.add(descField);

                int res = JOptionPane.showConfirmDialog(TeacherDashboard.this, form, "Add Course", JOptionPane.OK_CANCEL_OPTION);
                if (res == JOptionPane.OK_OPTION) {
                    if (titleField.getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(TeacherDashboard.this, "Title is required!");
                        return;
                    }
                    Course c = new Course();
                    c.setTitle(titleField.getText().trim());
                    c.setDescription(descField.getText().trim());
                    c.setTeacherId(currentUser.getUserId());
                    if (courseDAO.createCourse(c)) {
                        JOptionPane.showMessageDialog(TeacherDashboard.this, "Course added!");
                        loadCourses();
                    } else {
                        JOptionPane.showMessageDialog(TeacherDashboard.this, "Failed to add course.");
                    }
                }
            }
        });

        deleteBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = table.getSelectedRow();
                if (row == -1) { JOptionPane.showMessageDialog(TeacherDashboard.this, "Select a course first."); return; }
                int id = (int) courseModel.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(TeacherDashboard.this, "Delete this course?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    courseDAO.deleteCourse(id);
                    loadCourses();
                }
            }
        });

        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { loadCourses(); }
        });

        return panel;
    }

    private void loadCourses() {
        courseModel.setRowCount(0);
        List<Course> list = courseDAO.getCoursesByTeacher(currentUser.getUserId());
        for (Course c : list) {
            courseModel.addRow(new Object[]{c.getCourseId(), c.getTitle(), c.getDescription(), c.getCreatedAt()});
        }
    }

    // ── Notes Tab ─────────────────────────────────────────────
    private JPanel buildNotesTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 248, 252));

        String[] cols = {"ID", "Course", "Title", "Uploaded"};
        noteModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        loadNotes();
        JTable noteTable = new JTable(noteModel);
        noteTable.setRowHeight(25);
        noteTable.getTableHeader().setBackground(new Color(200, 220, 240));
        panel.add(new JScrollPane(noteTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnPanel.setOpaque(false);

        JButton addBtn = new JButton("+ Upload Note");
        addBtn.setBackground(new Color(39, 174, 96));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);

        JButton viewBtn = new JButton("View Content");
        viewBtn.setBackground(new Color(46, 117, 182));
        viewBtn.setForeground(Color.WHITE);
        viewBtn.setFocusPainted(false);

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setBackground(new Color(192, 57, 43));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFocusPainted(false);

        btnPanel.add(addBtn);
        btnPanel.add(viewBtn);
        btnPanel.add(deleteBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        // store notes list so we can view content
        final List<Note>[] notesList = new List[]{new ArrayList<>()};
        notesList[0] = noteDAO.getNotesByTeacher(currentUser.getUserId());

        addBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                List<Course> courses = courseDAO.getCoursesByTeacher(currentUser.getUserId());
                if (courses.isEmpty()) {
                    JOptionPane.showMessageDialog(TeacherDashboard.this, "Please add a course first.");
                    return;
                }
                JComboBox<Course> courseBox = new JComboBox<>(courses.toArray(new Course[0]));
                JTextField titleField = new JTextField();
                JTextArea contentArea = new JTextArea(5, 25);
                contentArea.setLineWrap(true);

                JPanel form = new JPanel(new GridLayout(3, 2, 5, 8));
                form.add(new JLabel("Course:")); form.add(courseBox);
                form.add(new JLabel("Title:")); form.add(titleField);
                form.add(new JLabel("Content:")); form.add(new JScrollPane(contentArea));

                int res = JOptionPane.showConfirmDialog(TeacherDashboard.this, form, "Upload Note", JOptionPane.OK_CANCEL_OPTION);
                if (res == JOptionPane.OK_OPTION) {
                    if (titleField.getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(TeacherDashboard.this, "Title is required!");
                        return;
                    }
                    Note n = new Note();
                    n.setCourseId(((Course) courseBox.getSelectedItem()).getCourseId());
                    n.setTitle(titleField.getText().trim());
                    n.setContent(contentArea.getText().trim());
                    if (noteDAO.addNote(n)) {
                        JOptionPane.showMessageDialog(TeacherDashboard.this, "Note uploaded!");
                        notesList[0] = noteDAO.getNotesByTeacher(currentUser.getUserId());
                        loadNotes();
                    } else {
                        JOptionPane.showMessageDialog(TeacherDashboard.this, "Failed to upload note.");
                    }
                }
            }
        });

        viewBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = noteTable.getSelectedRow();
                if (row == -1) { JOptionPane.showMessageDialog(TeacherDashboard.this, "Select a note first."); return; }
                if (row < notesList[0].size()) {
                    Note n = notesList[0].get(row);
                    JTextArea area = new JTextArea(n.getContent());
                    area.setEditable(false);
                    area.setLineWrap(true);
                    area.setFont(new Font("Arial", Font.PLAIN, 13));
                    JOptionPane.showMessageDialog(TeacherDashboard.this,
                        new JScrollPane(area), "Note: " + n.getTitle(), JOptionPane.PLAIN_MESSAGE);
                }
            }
        });

        deleteBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = noteTable.getSelectedRow();
                if (row == -1) { JOptionPane.showMessageDialog(TeacherDashboard.this, "Select a note first."); return; }
                int id = (int) noteModel.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(TeacherDashboard.this, "Delete this note?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    noteDAO.deleteNote(id);
                    notesList[0] = noteDAO.getNotesByTeacher(currentUser.getUserId());
                    loadNotes();
                }
            }
        });

        return panel;
    }

    private void loadNotes() {
        noteModel.setRowCount(0);
        List<Note> notes = noteDAO.getNotesByTeacher(currentUser.getUserId());
        for (Note n : notes) {
            noteModel.addRow(new Object[]{n.getNoteId(), n.getCourseTitle(), n.getTitle(), n.getUploadedAt()});
        }
    }

    // ── Assignments Tab ───────────────────────────────────────
    private JPanel buildAssignmentsTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 248, 252));

        // top: assignment list
        String[] aCols = {"ID", "Course", "Title", "Due Date", "Max Marks"};
        assignmentModel = new DefaultTableModel(aCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        loadAssignments();
        JTable assignmentTable = new JTable(assignmentModel);
        assignmentTable.setRowHeight(25);
        assignmentTable.getTableHeader().setBackground(new Color(200, 220, 240));

        // bottom: submissions for selected assignment
        JLabel subLabel = new JLabel("Submissions for selected assignment:");
        subLabel.setFont(new Font("Arial", Font.BOLD, 12));

        String[] sCols = {"Student", "Answer (Preview)", "Attached File", "Submitted At", "Marks", "Status"};
        submissionModel = new DefaultTableModel(sCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable subTable = new JTable(submissionModel);
        subTable.setRowHeight(25);
        subTable.getTableHeader().setBackground(new Color(200, 220, 240));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            new JScrollPane(assignmentTable), new JScrollPane(subTable));
        splitPane.setDividerLocation(250);
        panel.add(splitPane, BorderLayout.CENTER);

        // buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnPanel.setOpaque(false);

        JButton addBtn = new JButton("+ Create Assignment");
        addBtn.setBackground(new Color(39, 174, 96));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);

        JButton viewSubsBtn = new JButton("View Submissions");
        viewSubsBtn.setBackground(new Color(46, 117, 182));
        viewSubsBtn.setForeground(Color.WHITE);
        viewSubsBtn.setFocusPainted(false);

        // Open attached PDF file
        JButton openFileBtn = new JButton("Open Attached File");
        openFileBtn.setBackground(new Color(100, 60, 160));
        openFileBtn.setForeground(Color.WHITE);
        openFileBtn.setFocusPainted(false);

        JButton gradeBtn = new JButton("Grade Selected Submission");
        gradeBtn.setBackground(new Color(243, 156, 18));
        gradeBtn.setForeground(Color.WHITE);
        gradeBtn.setFocusPainted(false);

        JButton deleteBtn = new JButton("Delete Assignment");
        deleteBtn.setBackground(new Color(192, 57, 43));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFocusPainted(false);

        btnPanel.add(addBtn);
        btnPanel.add(viewSubsBtn);
        btnPanel.add(openFileBtn);
        btnPanel.add(gradeBtn);
        btnPanel.add(deleteBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        // keep track of submissions for grading
        final List<Submission>[] currentSubs = new List[]{new ArrayList<>()};

        addBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                List<Course> courses = courseDAO.getCoursesByTeacher(currentUser.getUserId());
                if (courses.isEmpty()) { JOptionPane.showMessageDialog(TeacherDashboard.this, "Add a course first."); return; }
                JComboBox<Course> courseBox = new JComboBox<>(courses.toArray(new Course[0]));
                JTextField titleF = new JTextField();
                JTextField descF = new JTextField();
                JTextField dueF = new JTextField("YYYY-MM-DD");
                JSpinner marksSpinner = new JSpinner(new SpinnerNumberModel(100, 1, 500, 1));

                JPanel form = new JPanel(new GridLayout(5, 2, 5, 8));
                form.add(new JLabel("Course:")); form.add(courseBox);
                form.add(new JLabel("Title:")); form.add(titleF);
                form.add(new JLabel("Description:")); form.add(descF);
                form.add(new JLabel("Due Date:")); form.add(dueF);
                form.add(new JLabel("Max Marks:")); form.add(marksSpinner);

                int res = JOptionPane.showConfirmDialog(TeacherDashboard.this, form, "Create Assignment", JOptionPane.OK_CANCEL_OPTION);
                if (res == JOptionPane.OK_OPTION) {
                    if (titleF.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(TeacherDashboard.this, "Title required!"); return; }
                    Assignment a = new Assignment();
                    a.setCourseId(((Course) courseBox.getSelectedItem()).getCourseId());
                    a.setTitle(titleF.getText().trim());
                    a.setDescription(descF.getText().trim());
                    a.setDueDate(dueF.getText().trim());
                    a.setMaxMarks((int) marksSpinner.getValue());
                    if (assignmentDAO.createAssignment(a)) {
                        JOptionPane.showMessageDialog(TeacherDashboard.this, "Assignment created!");
                        loadAssignments();
                    } else {
                        JOptionPane.showMessageDialog(TeacherDashboard.this, "Failed.");
                    }
                }
            }
        });

        viewSubsBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = assignmentTable.getSelectedRow();
                if (row == -1) { JOptionPane.showMessageDialog(TeacherDashboard.this, "Select an assignment first."); return; }
                int aId = (int) assignmentModel.getValueAt(row, 0);
                currentSubs[0] = assignmentDAO.getSubmissionsForAssignment(aId);
                submissionModel.setRowCount(0);
                for (Submission s : currentSubs[0]) {
                    String preview = s.getContent() != null && s.getContent().length() > 40
                        ? s.getContent().substring(0, 40) + "..." : s.getContent();
                    String fileDisplay = s.hasFile() ? s.getFileName() : "None";
                    submissionModel.addRow(new Object[]{
                        s.getStudentName(), preview, fileDisplay,
                        s.getSubmittedAt(), s.getGradeDisplay(), s.isGraded() ? "Graded" : "Pending"
                    });
                }
            }
        });

        // Open the attached PDF file in the system default viewer
        openFileBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int sRow = subTable.getSelectedRow();
                if (sRow == -1) { JOptionPane.showMessageDialog(TeacherDashboard.this, "Select a submission first."); return; }
                if (sRow >= currentSubs[0].size()) return;
                Submission sub = currentSubs[0].get(sRow);
                if (!sub.hasFile()) {
                    JOptionPane.showMessageDialog(TeacherDashboard.this, "This submission has no attached file.");
                    return;
                }
                java.io.File file = new java.io.File(sub.getFilePath());
                if (!file.exists()) {
                    JOptionPane.showMessageDialog(TeacherDashboard.this,
                        "File not found at: " + sub.getFilePath() +
                        "\nThe file may have been moved or deleted.", "File Not Found", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                try {
                    java.awt.Desktop.getDesktop().open(file);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(TeacherDashboard.this,
                        "Cannot open file. Make sure a PDF viewer is installed.\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        gradeBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int sRow = subTable.getSelectedRow();
                if (sRow == -1) { JOptionPane.showMessageDialog(TeacherDashboard.this, "Select a submission first."); return; }
                int aRow = assignmentTable.getSelectedRow();
                if (aRow == -1) { JOptionPane.showMessageDialog(TeacherDashboard.this, "Select an assignment first."); return; }
                int maxMarks = (int) assignmentModel.getValueAt(aRow, 4);
                String input = JOptionPane.showInputDialog(TeacherDashboard.this, "Enter marks (0 to " + maxMarks + "):");
                if (input == null || input.trim().isEmpty()) return;
                try {
                    int marks = Integer.parseInt(input.trim());
                    if (marks < 0 || marks > maxMarks) {
                        JOptionPane.showMessageDialog(TeacherDashboard.this, "Marks must be between 0 and " + maxMarks);
                        return;
                    }
                    Submission sub = currentSubs[0].get(sRow);
                    if (assignmentDAO.gradeSubmission(sub.getSubmissionId(), marks)) {
                        JOptionPane.showMessageDialog(TeacherDashboard.this, "Graded successfully!");
                        // refresh submissions
                        viewSubsBtn.doClick();
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(TeacherDashboard.this, "Please enter a valid number.");
                }
            }
        });

        deleteBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = assignmentTable.getSelectedRow();
                if (row == -1) { JOptionPane.showMessageDialog(TeacherDashboard.this, "Select an assignment first."); return; }
                int id = (int) assignmentModel.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(TeacherDashboard.this, "Delete this assignment?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    assignmentDAO.deleteAssignment(id);
                    loadAssignments();
                    submissionModel.setRowCount(0);
                }
            }
        });

        return panel;
    }

    private void loadAssignments() {
        assignmentModel.setRowCount(0);
        List<Assignment> list = assignmentDAO.getAssignmentsByTeacher(currentUser.getUserId());
        for (Assignment a : list) {
            assignmentModel.addRow(new Object[]{a.getAssignmentId(), a.getCourseTitle(), a.getTitle(), a.getDueDate(), a.getMaxMarks()});
        }
    }

    // ── Quizzes Tab ───────────────────────────────────────────
    private JPanel buildQuizzesTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 248, 252));

        String[] cols = {"ID", "Course", "Title", "Total Marks", "Created"};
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

        JButton createBtn = new JButton("+ Create Quiz");
        createBtn.setBackground(new Color(39, 174, 96));
        createBtn.setForeground(Color.WHITE);
        createBtn.setFocusPainted(false);

        JButton resultsBtn = new JButton("View Results");
        resultsBtn.setBackground(new Color(46, 117, 182));
        resultsBtn.setForeground(Color.WHITE);
        resultsBtn.setFocusPainted(false);

        JButton deleteBtn = new JButton("Delete Quiz");
        deleteBtn.setBackground(new Color(192, 57, 43));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFocusPainted(false);

        btnPanel.add(createBtn);
        btnPanel.add(resultsBtn);
        btnPanel.add(deleteBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        createBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showCreateQuizDialog();
                loadQuizzes();
            }
        });

        resultsBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = quizTable.getSelectedRow();
                if (row == -1) { JOptionPane.showMessageDialog(TeacherDashboard.this, "Select a quiz first."); return; }
                int quizId = (int) quizModel.getValueAt(row, 0);
                String title = (String) quizModel.getValueAt(row, 2);
                showQuizResults(quizId, title);
            }
        });

        deleteBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = quizTable.getSelectedRow();
                if (row == -1) { JOptionPane.showMessageDialog(TeacherDashboard.this, "Select a quiz first."); return; }
                int id = (int) quizModel.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(TeacherDashboard.this, "Delete this quiz?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    quizDAO.deleteQuiz(id);
                    loadQuizzes();
                }
            }
        });

        return panel;
    }

    private void loadQuizzes() {
        quizModel.setRowCount(0);
        List<Quiz> list = quizDAO.getQuizzesByTeacher(currentUser.getUserId());
        for (Quiz q : list) {
            quizModel.addRow(new Object[]{q.getQuizId(), q.getCourseTitle(), q.getTitle(), q.getTotalMarks(), q.getCreatedAt()});
        }
    }

    private void showCreateQuizDialog() {
        List<Course> courses = courseDAO.getCoursesByTeacher(currentUser.getUserId());
        if (courses.isEmpty()) { JOptionPane.showMessageDialog(this, "Add a course first."); return; }

        JDialog dialog = new JDialog(this, "Create Quiz", true);
        dialog.setSize(500, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(5, 5));

        // quiz info at top
        JPanel topPanel = new JPanel(new GridLayout(2, 2, 5, 8));
        topPanel.setBorder(BorderFactory.createTitledBorder("Quiz Info"));
        JComboBox<Course> courseBox = new JComboBox<>(courses.toArray(new Course[0]));
        JTextField titleField = new JTextField();
        topPanel.add(new JLabel("Course:")); topPanel.add(courseBox);
        topPanel.add(new JLabel("Title:")); topPanel.add(titleField);
        dialog.add(topPanel, BorderLayout.NORTH);

        // questions list in middle
        ArrayList<QuizQuestion> questions = new ArrayList<>();
        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> questionList = new JList<>(listModel);
        questionList.setBorder(BorderFactory.createTitledBorder("Questions"));
        dialog.add(new JScrollPane(questionList), BorderLayout.CENTER);

        // buttons at bottom
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        JButton addQBtn = new JButton("+ Add Question");
        addQBtn.setBackground(new Color(39, 174, 96));
        addQBtn.setForeground(Color.WHITE);
        addQBtn.setFocusPainted(false);

        JButton saveBtn = new JButton("Save Quiz");
        saveBtn.setBackground(new Color(46, 117, 182));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFocusPainted(false);

        btnPanel.add(addQBtn);
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        addQBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JTextField qText = new JTextField();
                JTextField optA = new JTextField();
                JTextField optB = new JTextField();
                JTextField optC = new JTextField();
                JTextField optD = new JTextField();
                JComboBox<String> correctBox = new JComboBox<>(new String[]{"A", "B", "C", "D"});
                JSpinner marksSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));

                JPanel qForm = new JPanel(new GridLayout(7, 2, 5, 8));
                qForm.add(new JLabel("Question:")); qForm.add(qText);
                qForm.add(new JLabel("Option A:")); qForm.add(optA);
                qForm.add(new JLabel("Option B:")); qForm.add(optB);
                qForm.add(new JLabel("Option C:")); qForm.add(optC);
                qForm.add(new JLabel("Option D:")); qForm.add(optD);
                qForm.add(new JLabel("Correct Option:")); qForm.add(correctBox);
                qForm.add(new JLabel("Marks:")); qForm.add(marksSpinner);

                int res = JOptionPane.showConfirmDialog(dialog, qForm, "Add Question", JOptionPane.OK_CANCEL_OPTION);
                if (res == JOptionPane.OK_OPTION) {
                    if (qText.getText().trim().isEmpty() || optA.getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, "Question and options are required!");
                        return;
                    }
                    QuizQuestion q = new QuizQuestion();
                    q.setQuestionText(qText.getText().trim());
                    q.setOptionA(optA.getText().trim());
                    q.setOptionB(optB.getText().trim());
                    q.setOptionC(optC.getText().trim());
                    q.setOptionD(optD.getText().trim());
                    q.setCorrectOption((String) correctBox.getSelectedItem());
                    q.setMarks((int) marksSpinner.getValue());
                    questions.add(q);
                    listModel.addElement((questions.size()) + ". " + q.getQuestionText() + " [Correct: " + q.getCorrectOption() + "]");
                }
            }
        });

        saveBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (titleField.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(dialog, "Quiz title required!"); return; }
                if (questions.isEmpty()) { JOptionPane.showMessageDialog(dialog, "Add at least one question!"); return; }

                Quiz quiz = new Quiz();
                quiz.setCourseId(((Course) courseBox.getSelectedItem()).getCourseId());
                quiz.setTitle(titleField.getText().trim());
                int total = 0;
                for (QuizQuestion q : questions) total += q.getMarks();
                quiz.setTotalMarks(total);

                int quizId = quizDAO.createQuiz(quiz);
                if (quizId > 0) {
                    for (QuizQuestion q : questions) {
                        q.setQuizId(quizId);
                        quizDAO.addQuestion(q);
                    }
                    JOptionPane.showMessageDialog(dialog, "Quiz created with " + questions.size() + " questions!");
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to create quiz.");
                }
            }
        });

        cancelBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { dialog.dispose(); }
        });

        dialog.setVisible(true);
    }

    private void showQuizResults(int quizId, String title) {
        String[] cols = {"Student", "Score", "Date"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        List<QuizAttempt> attempts = quizDAO.getAttemptsByQuiz(quizId);
        for (QuizAttempt a : attempts) {
            model.addRow(new Object[]{a.getStudentName(), a.getScoreDisplay(), a.getAttemptedAt()});
        }
        JTable table = new JTable(model);
        table.setRowHeight(25);
        if (attempts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No students have attempted this quiz yet.");
        } else {
            JOptionPane.showMessageDialog(this, new JScrollPane(table), "Results: " + title, JOptionPane.PLAIN_MESSAGE);
        }
    }

    // ── Performance Tab ───────────────────────────────────────
    private JPanel buildPerformanceTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 248, 252));

        JTabbedPane innerTabs = new JTabbedPane();

        // assignment grades
        String[] aCols = {"Assignment", "Course", "Student", "Marks", "Status"};
        perfModel = new DefaultTableModel(aCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        try {
            List<Assignment> assignments = assignmentDAO.getAssignmentsByTeacher(currentUser.getUserId());
            for (Assignment a : assignments) {
                List<Submission> subs = assignmentDAO.getSubmissionsForAssignment(a.getAssignmentId());
                for (Submission s : subs) {
                    perfModel.addRow(new Object[]{a.getTitle(), a.getCourseTitle(), s.getStudentName(), s.getGradeDisplay(), s.isGraded() ? "Graded" : "Pending"});
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        JTable perfTable = new JTable(perfModel);
        perfTable.setRowHeight(25);
        perfTable.getTableHeader().setBackground(new Color(200, 220, 240));
        innerTabs.addTab("Assignment Grades", new JScrollPane(perfTable));

        // quiz scores
        String[] qCols = {"Quiz", "Course", "Student", "Score", "Date"};
        DefaultTableModel quizPerfModel = new DefaultTableModel(qCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        try {
            List<Quiz> quizzes = quizDAO.getQuizzesByTeacher(currentUser.getUserId());
            for (Quiz q : quizzes) {
                List<QuizAttempt> attempts = quizDAO.getAttemptsByQuiz(q.getQuizId());
                for (QuizAttempt a : attempts) {
                    quizPerfModel.addRow(new Object[]{q.getTitle(), q.getCourseTitle(), a.getStudentName(), a.getScoreDisplay(), a.getAttemptedAt()});
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        JTable quizPerfTable = new JTable(quizPerfModel);
        quizPerfTable.setRowHeight(25);
        quizPerfTable.getTableHeader().setBackground(new Color(200, 220, 240));
        innerTabs.addTab("Quiz Scores", new JScrollPane(quizPerfTable));

        panel.add(innerTabs, BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFocusPainted(false);
        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(TeacherDashboard.this, "Please close and reopen Performance tab to refresh.");
            }
        });
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setOpaque(false);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }
}
