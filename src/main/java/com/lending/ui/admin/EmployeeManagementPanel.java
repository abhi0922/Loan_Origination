
package com.lending.ui.admin;

import com.lending.model.User;
import com.lending.model.EmployeeType;
import com.lending.service.EmployeeManagementService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class EmployeeManagementPanel extends JPanel {

    private JTextField nameField;
    private JTextField emailField;
    private JTextField mobileField;
    private JPasswordField passwordField;
    private JComboBox<EmployeeType> employeeTypeBox;

    private final EmployeeManagementService employeeService =
            new EmployeeManagementService();

    private final User admin;

    public EmployeeManagementPanel(User admin) {
        this.admin = admin;

        setLayout(new GridBagLayout());

        JPanel form = new JPanel(new GridLayout(6, 2, 12, 15));
        form.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        form.add(new JLabel("Employee Name:"));
        nameField = new JTextField();
        form.add(nameField);

        form.add(new JLabel("Email:"));
        emailField = new JTextField();
        form.add(emailField);

        form.add(new JLabel("Mobile:"));
        mobileField = new JTextField();
        form.add(mobileField);

        form.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        form.add(passwordField);

        form.add(new JLabel("Employee Type:"));

        employeeTypeBox = new JComboBox<>(new EmployeeType[]{
                EmployeeType.REVIEWER,
                EmployeeType.CREDIT_APPROVER,
                EmployeeType.DISBURSEMENT_OFFICER
        });

        form.add(employeeTypeBox);

        JButton createButton = new JButton("Create Employee");
        form.add(new JLabel());
        form.add(createButton);

        createButton.addActionListener(e -> createEmployee());

        add(form);
    }

    private void createEmployee() {

        User employee = new User();

        employee.setFullName(nameField.getText().trim());
        employee.setEmail(emailField.getText().trim());
        employee.setMobile(mobileField.getText().trim());
        employee.setPassword(
                new String(passwordField.getPassword())
        );

        EmployeeType type =
                (EmployeeType) employeeTypeBox.getSelectedItem();

        try {
            boolean created = employeeService.createEmployee(
                    admin, employee, type
            );

            if (created) {
                JOptionPane.showMessageDialog(
                        this, "Employee created successfully!"
                );

                nameField.setText("");
                emailField.setText("");
                mobileField.setText("");
                passwordField.setText("");
            }

        } catch (SQLException | IllegalArgumentException |
                 SecurityException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
