package com.lending.ui;

import com.lending.model.User;
import com.lending.service.AuthenticationService;

import javax.swing.*;
import java.awt.*;

public class CustomerRegistrationFrame extends JFrame {

    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField mobileField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();

    private final AuthenticationService authService =
            new AuthenticationService();

    public CustomerRegistrationFrame() {

        setTitle("Customer Registration");
        setSize(450, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 15));
        form.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        form.add(new JLabel("Full Name:"));
        form.add(nameField);

        form.add(new JLabel("Email:"));
        form.add(emailField);

        form.add(new JLabel("Mobile:"));
        form.add(mobileField);

        form.add(new JLabel("Password:"));
        form.add(passwordField);

        JButton registerButton = new JButton("Register");
        JButton cancelButton = new JButton("Cancel");

        form.add(cancelButton);
        form.add(registerButton);

        registerButton.addActionListener(e -> registerCustomer());
        cancelButton.addActionListener(e -> dispose());

        add(form);
    }

    private void registerCustomer() {

        User customer = new User();

        customer.setFullName(nameField.getText().trim());
        customer.setEmail(emailField.getText().trim());
        customer.setMobile(mobileField.getText().trim());
        customer.setPassword(
                new String(passwordField.getPassword())
        );

        try {
            boolean registered = authService.register(customer);

            if (registered) {
                JOptionPane.showMessageDialog(
                        this,
                        "Customer registered successfully!"
                );
                dispose();
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Registration Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}