
package com.lending.ui.customer;

import com.lending.model.User;
import com.lending.model.CustomerProfile;
import com.lending.model.LoanApplication;
import com.lending.service.LoanService;
import com.lending.service.ProfileService;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;

public class LoanApplicationPanel extends JPanel {

    private final User user;
    private final LoanService loanService = new LoanService();
    private final ProfileService profileService = new ProfileService();

    private JComboBox<String> loanType;
    private JTextField amountField;
    private JTextField tenureField;
    private JTextField existingEmiField;
    private JTextField branchNameField;
    private JTextField branchCodeField;

    public LoanApplicationPanel(User user) {
        this.user = user;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("Apply for Loan");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(7, 2, 12, 15));

        loanType = new JComboBox<>(new String[]{
                "PERSONAL", "EDUCATION"
        });

        amountField = new JTextField();
        tenureField = new JTextField();
        existingEmiField = new JTextField("0");
        branchNameField = new JTextField();
        branchCodeField = new JTextField();

        form.add(new JLabel("Loan Type:"));
        form.add(loanType);

        form.add(new JLabel("Loan Amount (₹):"));
        form.add(amountField);

        form.add(new JLabel("Tenure (Months):"));
        form.add(tenureField);

        form.add(new JLabel("Existing Monthly EMI (₹):"));
        form.add(existingEmiField);

        form.add(new JLabel("Branch Name:"));
        form.add(branchNameField);

        form.add(new JLabel("Branch Code:"));
        form.add(branchCodeField);

        JButton applyButton = new JButton("Submit Application");
        form.add(new JLabel());
        form.add(applyButton);

        add(form, BorderLayout.CENTER);

        applyButton.addActionListener(e -> applyForLoan());
    }

    private void applyForLoan() {
        try {
            CustomerProfile profile =
                    profileService.getProfile(user.getUserId());

            if (profile == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please save your profile before applying for a loan."
                );
                return;
            }

            if (branchNameField.getText().trim().isEmpty()
                    || branchCodeField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter Branch Name and Branch Code."
                );
                return;
            }

            LoanApplication loan = new LoanApplication();

            loan.setLoanType((String) loanType.getSelectedItem());
            loan.setLoanAmount(
                    new BigDecimal(amountField.getText().trim())
            );
            loan.setTenureMonths(
                    Integer.parseInt(tenureField.getText().trim())
            );

            loan.setBranchName(branchNameField.getText().trim());
            loan.setBranchCode(branchCodeField.getText().trim());

            BigDecimal existingEMI =
                    new BigDecimal(existingEmiField.getText().trim());

            boolean success = loanService.applyForLoan(
                    profile, loan, existingEMI
            );

            if (success) {
                JOptionPane.showMessageDialog(
                        this,
                        "Loan application submitted successfully!\n"
                                + "Application ID: " + loan.getApplicationId()
                                + "\nMonthly EMI: ₹" + loan.getMonthlyEmi()
                                + "\nBranch: " + loan.getBranchName()
                                + " (" + loan.getBranchCode() + ")"
                                + "\nStatus: " + loan.getStatus()
                );

                amountField.setText("");
                tenureField.setText("");
                existingEmiField.setText("0");
                branchNameField.setText("");
                branchCodeField.setText("");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid numeric values."
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage()
            );
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Database error: " + ex.getMessage()
            );
        }
    }
}
