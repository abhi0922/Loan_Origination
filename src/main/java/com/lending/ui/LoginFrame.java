
package com.lending.ui;

import com.lending.model.User;
import com.lending.service.AuthenticationService;
import com.lending.model.AuditLog;
import com.lending.service.AuditService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    private final AuthenticationService authService =
            new AuthenticationService();

    public LoginFrame() {

        setTitle("Mini Loan Origination System - Login");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Welcome Back");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Email:"), gbc);

        emailField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(emailField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Password:"), gbc);

        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Create New Account");

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        panel.add(loginButton, gbc);
        gbc.gridy++;
        panel.add(registerButton, gbc);

        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e ->
                new CustomerRegistrationFrame().setVisible(true)
        );

        add(panel);
    }

    private void handleLogin() {

        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        try {
            User user = authService.login(email, password);

            if (user == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Invalid email or password."
                );
                return;
            }

            // Record successful login
            try {
                AuditLog log = new AuditLog();
                log.setUserId(user.getUserId());
                log.setAction("LOGIN");
                log.setDetails(
                        user.getFullName() + " logged in successfully"
                );

                new AuditService().logActivity(log);

            } catch (SQLException auditException) {
                auditException.printStackTrace();
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Welcome, " + user.getFullName()
            );

            new MainFrame(user).setVisible(true);
            dispose();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Database error: " + ex.getMessage()
            );
        }

    }
}
