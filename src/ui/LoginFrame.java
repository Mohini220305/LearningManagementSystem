package ui;

import dao.UserDAO;
import models.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// Login screen - first window that opens
public class LoginFrame extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JLabel messageLabel;

    public LoginFrame() {
        setTitle("Online Learning Management System - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // main panel
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 248, 255));

        // title label
        JLabel titleLabel = new JLabel("LMS - Login");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(30, 78, 121));
        titleLabel.setBounds(130, 20, 200, 30);
        panel.add(titleLabel);

        // email
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(50, 70, 100, 25);
        panel.add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(150, 70, 200, 25);
        panel.add(emailField);

        // password
        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 110, 100, 25);
        panel.add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(150, 110, 200, 25);
        panel.add(passwordField);

        // message for errors
        messageLabel = new JLabel("");
        messageLabel.setForeground(Color.RED);
        messageLabel.setBounds(50, 145, 300, 25);
        panel.add(messageLabel);

        // login button
        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(150, 175, 100, 30);
        loginBtn.setBackground(new Color(46, 117, 182));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        panel.add(loginBtn);

        // hint label
        JLabel hintLabel = new JLabel("Default admin: admin@lms.com / admin123");
        hintLabel.setFont(new Font("Arial", Font.ITALIC, 10));
        hintLabel.setForeground(Color.GRAY);
        hintLabel.setBounds(50, 215, 300, 20);
        panel.add(hintLabel);

        add(panel);

        // login button action
        loginBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                doLogin();
            }
        });

        // also login on enter key
        passwordField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    doLogin();
                }
            }
        });
    }

    private void doLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter email and password.");
            return;
        }

        UserDAO userDAO = new UserDAO();
        User user = userDAO.login(email, password);

        if (user == null) {
            messageLabel.setText("Wrong email or password!");
            passwordField.setText("");
            return;
        }

        // open correct dashboard based on role
        dispose(); // close login window

        if (user.getRole().equals("ADMIN")) {
            AdminDashboard admin = new AdminDashboard(user);
            admin.setVisible(true);
        } else if (user.getRole().equals("TEACHER")) {
            TeacherDashboard teacher = new TeacherDashboard(user);
            teacher.setVisible(true);
        } else {
            StudentDashboard student = new StudentDashboard(user);
            student.setVisible(true);
        }
    }
}
