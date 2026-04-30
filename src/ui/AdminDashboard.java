package ui;

import dao.UserDAO;
import dao.CourseDAO;
import models.User;
import models.Course;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

// Admin Dashboard - manage users and courses
public class AdminDashboard extends JFrame {

    private User currentUser;
    private UserDAO userDAO = new UserDAO();
    private CourseDAO courseDAO = new CourseDAO();

    // tables
    private JTable userTable;
    private JTable courseTable;
    private DefaultTableModel userTableModel;
    private DefaultTableModel courseTableModel;

    public AdminDashboard(User user) {
        this.currentUser = user;

        setTitle("LMS - Admin Dashboard");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // top panel with welcome message and logout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(30, 78, 121));
        topPanel.setPreferredSize(new Dimension(0, 45));

        JLabel welcomeLabel = new JLabel("  Welcome, " + user.getName() + "  |  Role: ADMIN");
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
        JButton changePwdBtn = new JButton("Change Password");
        changePwdBtn.setBackground(new Color(80, 120, 170));
        changePwdBtn.setForeground(Color.WHITE);
        changePwdBtn.setFocusPainted(false);
        final models.User userRef = user;
        changePwdBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new ChangePasswordFrame(userRef, false).setVisible(true);
            }
        });
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        logoutPanel.setOpaque(false);
        logoutPanel.add(changePwdBtn);
        logoutPanel.add(logoutBtn);
        topPanel.add(logoutPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // tabs for different sections
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.PLAIN, 13));

        tabs.addTab("Overview", buildOverviewTab());
        tabs.addTab("Manage Users", buildUsersTab());
        tabs.addTab("Manage Courses", buildCoursesTab());

        add(tabs, BorderLayout.CENTER);
    }

    // Overview tab - shows summary stats
    private JPanel buildOverviewTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(new Color(245, 248, 252));

        // stats at top
        List<User> allUsers = userDAO.getAllUsers();
        int totalUsers = allUsers.size();
        int teacherCount = 0;
        int studentCount = 0;
        for (User u : allUsers) {
            if (u.getRole().equals("TEACHER")) teacherCount++;
            if (u.getRole().equals("STUDENT")) studentCount++;
        }
        int totalCourses = courseDAO.getAllCourses().size();

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        statsPanel.setOpaque(false);
        statsPanel.add(makeStatCard("Total Users", String.valueOf(totalUsers), new Color(46, 117, 182)));
        statsPanel.add(makeStatCard("Teachers", String.valueOf(teacherCount), new Color(39, 174, 96)));
        statsPanel.add(makeStatCard("Students", String.valueOf(studentCount), new Color(155, 89, 182)));
        statsPanel.add(makeStatCard("Courses", String.valueOf(totalCourses), new Color(243, 156, 18)));
        panel.add(statsPanel, BorderLayout.NORTH);

        // all users table below
        JLabel label = new JLabel("All Users:");
        label.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(label, BorderLayout.CENTER);

        String[] cols = {"ID", "Name", "Email", "Role", "Joined"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (User u : allUsers) {
            model.addRow(new Object[]{u.getUserId(), u.getName(), u.getEmail(), u.getRole(), u.getCreatedAt()});
        }
        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.getTableHeader().setBackground(new Color(200, 220, 240));
        table.setEnabled(false);
        panel.add(new JScrollPane(table), BorderLayout.SOUTH);

        return panel;
    }

    // Users tab
    private JPanel buildUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 248, 252));

        // table
        String[] cols = {"ID", "Name", "Email", "Role", "Joined"};
        userTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        loadUsers();
        userTable = new JTable(userTableModel);
        userTable.setRowHeight(25);
        userTable.getTableHeader().setBackground(new Color(200, 220, 240));
        panel.add(new JScrollPane(userTable), BorderLayout.CENTER);

        // buttons at bottom
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnPanel.setOpaque(false);

        JButton addBtn = new JButton("Add User");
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

        // add user action
        addBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showAddUserDialog();
            }
        });

        // delete user action
        deleteBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selectedRow = userTable.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Please select a user first.");
                    return;
                }
                int userId = (int) userTableModel.getValueAt(selectedRow, 0);
                String name = (String) userTableModel.getValueAt(selectedRow, 1);
                int confirm = JOptionPane.showConfirmDialog(AdminDashboard.this,
                    "Are you sure you want to delete user: " + name + "?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    userDAO.deleteUser(userId);
                    loadUsers();
                    JOptionPane.showMessageDialog(AdminDashboard.this, "User deleted.");
                }
            }
        });

        // refresh action
        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadUsers();
            }
        });

        return panel;
    }

    private void loadUsers() {
        userTableModel.setRowCount(0);
        List<User> users = userDAO.getAllUsers();
        for (User u : users) {
            userTableModel.addRow(new Object[]{u.getUserId(), u.getName(), u.getEmail(), u.getRole(), u.getCreatedAt()});
        }
    }

    private void showAddUserDialog() {
        // simple dialog to add user
        JTextField nameField  = new JTextField();
        JTextField emailField = new JTextField();
        JTextField passField  = new JTextField("pass123");
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"STUDENT", "TEACHER", "ADMIN"});

        JLabel emailHint = new JLabel("Must end with @lms.com");
        emailHint.setFont(new Font("Arial", Font.ITALIC, 10));
        emailHint.setForeground(Color.GRAY);

        JPanel form = new JPanel(new GridLayout(5, 2, 5, 8));
        form.add(new JLabel("Name:"));     form.add(nameField);
        form.add(new JLabel("Email:"));    form.add(emailField);
        form.add(new JLabel(""));          form.add(emailHint);
        form.add(new JLabel("Password:")); form.add(passField);
        form.add(new JLabel("Role:"));     form.add(roleBox);

        int result = JOptionPane.showConfirmDialog(this, form, "Add New User", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            if (nameField.getText().trim().isEmpty() || emailField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name and email are required!");
                return;
            }
            // Phase 3: validate email format
            if (!UserDAO.isValidEmail(emailField.getText().trim())) {
                JOptionPane.showMessageDialog(this,
                    "Invalid email.\nOnly @lms.com emails are accepted.\nExample: mohini@lms.com");
                return;
            }
            User newUser = new User();
            newUser.setName(nameField.getText().trim());
            newUser.setEmail(emailField.getText().trim());
            newUser.setPassword(passField.getText().trim().isEmpty() ? "pass123" : passField.getText().trim());
            newUser.setRole((String) roleBox.getSelectedItem());

            boolean success = userDAO.register(newUser);
            if (success) {
                JOptionPane.showMessageDialog(this, "User added! They will be prompted to change their password on first login.");
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed! Email may already exist.");
            }
        }
    }

    // Courses tab
    private JPanel buildCoursesTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 248, 252));

        String[] cols = {"ID", "Title", "Description", "Teacher", "Created"};
        courseTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        loadCourses();
        courseTable = new JTable(courseTableModel);
        courseTable.setRowHeight(25);
        courseTable.getTableHeader().setBackground(new Color(200, 220, 240));
        panel.add(new JScrollPane(courseTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnPanel.setOpaque(false);

        JButton deleteBtn = new JButton("Delete Selected Course");
        deleteBtn.setBackground(new Color(192, 57, 43));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFocusPainted(false);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFocusPainted(false);

        btnPanel.add(deleteBtn);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        deleteBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = courseTable.getSelectedRow();
                if (row == -1) { JOptionPane.showMessageDialog(AdminDashboard.this, "Select a course first."); return; }
                int courseId = (int) courseTableModel.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(AdminDashboard.this, "Delete this course?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    courseDAO.deleteCourse(courseId);
                    loadCourses();
                    JOptionPane.showMessageDialog(AdminDashboard.this, "Course deleted.");
                }
            }
        });

        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { loadCourses(); }
        });

        return panel;
    }

    private void loadCourses() {
        courseTableModel.setRowCount(0);
        List<Course> courses = courseDAO.getAllCourses();
        for (Course c : courses) {
            courseTableModel.addRow(new Object[]{c.getCourseId(), c.getTitle(), c.getDescription(), c.getTeacherName(), c.getCreatedAt()});
        }
    }

    // helper to make a simple stat card
    private JPanel makeStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 210, 225)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 28));
        valueLabel.setForeground(color);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        titleLabel.setForeground(Color.GRAY);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(titleLabel, BorderLayout.SOUTH);
        return card;
    }
}
