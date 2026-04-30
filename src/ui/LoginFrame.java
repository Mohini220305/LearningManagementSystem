package ui;

import dao.UserDAO;
import models.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {

    private JTextField     emailField;
    private JPasswordField passwordField;
    private JLabel         messageLabel;

    public LoginFrame() {
        setTitle("Online Learning Management System - Login");
        setSize(420, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 248, 255));

        // Title
        JLabel titleLabel = new JLabel("LMS - Login");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(30, 78, 121));
        titleLabel.setBounds(130, 20, 200, 30);
        panel.add(titleLabel);

        // Email
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(50, 70, 100, 25);
        panel.add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(150, 70, 200, 25);
        panel.add(emailField);

        // Password
        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 110, 100, 25);
        panel.add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(150, 110, 200, 25);
        panel.add(passwordField);

        // Error/message label
        messageLabel = new JLabel("");
        messageLabel.setForeground(Color.RED);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        messageLabel.setBounds(50, 142, 320, 20);
        panel.add(messageLabel);

        // Login button
        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(150, 168, 100, 30);
        loginBtn.setBackground(new Color(46, 117, 182));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        panel.add(loginBtn);

        // Forgot password link
        JButton forgotBtn = new JButton("Forgot Password?");
        forgotBtn.setBounds(120, 207, 160, 22);
        forgotBtn.setFont(new Font("Arial", Font.PLAIN, 11));
        forgotBtn.setForeground(new Color(46, 117, 182));
        forgotBtn.setBorderPainted(false);
        forgotBtn.setContentAreaFilled(false);
        forgotBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forgotBtn.setFocusPainted(false);
        panel.add(forgotBtn);

        // Hint
        JLabel hintLabel = new JLabel("Default admin: admin@lms.com / admin123");
        hintLabel.setFont(new Font("Arial", Font.ITALIC, 10));
        hintLabel.setForeground(Color.GRAY);
        hintLabel.setBounds(70, 238, 280, 18);
        panel.add(hintLabel);

        add(panel);

        // Actions
        loginBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { doLogin(); }
        });

        passwordField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin();
            }
        });

        forgotBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new ForgotPasswordFrame().setVisible(true);
            }
        });
    }

    private void doLogin() {
        String email    = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter email and password.");
            return;
        }

        // Email format validation
        if (!UserDAO.isValidEmail(email)) {
            messageLabel.setText("Email must end with @lms.com (e.g. yourname@lms.com)");
            return;
        }

        UserDAO userDAO = new UserDAO();
        User user = userDAO.login(email, password);

        if (user == null) {
            messageLabel.setText("Wrong email or password!");
            passwordField.setText("");
            return;
        }

        dispose();

        // Check first login — force password change before opening dashboard
        if (user.isFirstLogin()) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    new ChangePasswordFrame(user, true).setVisible(true);
                }
            });
            return;
        }

        // Normal login — open dashboard
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                if (user.isAdmin()) {
                    new AdminDashboard(user).setVisible(true);
                } else if (user.isTeacher()) {
                    new TeacherDashboard(user).setVisible(true);
                } else {
                    new StudentDashboard(user).setVisible(true);
                }
            }
        });
    }
}
