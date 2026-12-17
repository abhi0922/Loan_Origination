
package com.lending.ui.employee;

import com.lending.model.User;
import com.lending.model.LoanApplication;
import com.lending.model.CustomerProfile;
import com.lending.service.ReviewService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ReviewQueuePanel extends JPanel {

    private final User employee;
    private final ReviewService reviewService = new ReviewService();
    private final DefaultTableModel model;
    private final JTable table;

    public ReviewQueuePanel(User employee) {
        this.employee = employee;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Loan Review & KYC Verification");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Application ID", "Customer ID", "Loan Type",
                        "Amount", "Tenure", "EMI", "Loan Status",
                        "KYC Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton viewKycButton = new JButton("View Customer KYC");
        JButton verifyKycButton = new JButton("Verify KYC");
        JButton rejectKycButton = new JButton("Reject KYC");
        JButton approveButton = new JButton("Approve Loan");
        JButton rejectButton = new JButton("Reject Loan");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        buttons.add(refreshButton);
        buttons.add(viewKycButton);
        buttons.add(verifyKycButton);
        buttons.add(rejectKycButton);
        buttons.add(approveButton);
        buttons.add(rejectButton);

        add(buttons, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadApplications());
        viewKycButton.addActionListener(e -> viewKyc());
        verifyKycButton.addActionListener(e -> updateKyc(true));
        rejectKycButton.addActionListener(e -> updateKyc(false));
        approveButton.addActionListener(e -> updateStatus(true));
        rejectButton.addActionListener(e -> updateStatus(false));

        loadApplications();
    }

    private int getSelectedCustomerId() {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select an application.");
            return -1;
        }

        return (int) model.getValueAt(
                table.convertRowIndexToModel(selectedRow), 1);
    }

    private int getSelectedApplicationId() {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select an application.");
            return -1;
        }

        return (int) model.getValueAt(
                table.convertRowIndexToModel(selectedRow), 0);
    }

    private void loadApplications() {
        model.setRowCount(0);

        try {
            List<LoanApplication> applications =
                    reviewService.getReviewQueue(employee);

            for (LoanApplication loan : applications) {

                CustomerProfile profile =
                        reviewService.getCustomerKyc(
                                employee, loan.getUserId());

                String kycStatus = profile == null
                        || profile.getKycStatus() == null
                        ? "NOT SUBMITTED"
                        : profile.getKycStatus();

                model.addRow(new Object[]{
                        loan.getApplicationId(),
                        loan.getUserId(),
                        loan.getLoanType(),
                        "₹" + loan.getLoanAmount(),
                        loan.getTenureMonths(),
                        "₹" + loan.getMonthlyEmi(),
                        loan.getStatus(),
                        kycStatus
                });
            }

        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this, "Error: " + ex.getMessage());
        }
    }

    private void viewKyc() {
        int userId = getSelectedCustomerId();

        if (userId == -1) {
            return;
        }

        try {
            CustomerProfile profile =
                    reviewService.getCustomerKyc(employee, userId);

            if (profile == null
                    || profile.getKycDocumentNumber() == null
                    || profile.getKycDocumentNumber().isBlank()) {

                JOptionPane.showMessageDialog(
                        this, "Customer has not submitted KYC.");
                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Document Type: " + profile.getKycDocumentType()
                            + "\nDocument Number: "
                            + profile.getKycDocumentNumber()
                            + "\nKYC Status: " + profile.getKycStatus(),
                    "Customer KYC Details",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this, "Error: " + ex.getMessage());
        }
    }

    private void updateKyc(boolean verified) {
        int userId = getSelectedCustomerId();

        if (userId == -1) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                verified
                        ? "Verify this customer's KYC?"
                        : "Reject this customer's KYC?",
                "Confirm KYC Decision",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean success = reviewService.updateKycStatus(
                    employee, userId, verified);

            if (success) {
                JOptionPane.showMessageDialog(
                        this,
                        verified
                                ? "KYC verified successfully!"
                                : "KYC rejected. Customer can resubmit."
                );
                loadApplications();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "KYC could not be updated. Check whether it is pending."
                );
            }

        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this, "Error: " + ex.getMessage());
        }
    }

    private void updateStatus(boolean approve) {
        int applicationId = getSelectedApplicationId();

        if (applicationId == -1) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                approve
                        ? "Approve this application for credit approval?"
                        : "Reject this application?",
                "Confirm Loan Decision",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean success = approve
                    ? reviewService.approveApplication(
                    employee, applicationId)
                    : reviewService.rejectApplication(
                    employee, applicationId);

            if (success) {
                JOptionPane.showMessageDialog(
                        this,
                        approve
                                ? "Sent for credit approval!"
                                : "Application rejected!"
                );
                loadApplications();
            } else {
                JOptionPane.showMessageDialog(
                        this, "Unable to update application status.");
            }

        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this, "Error: " + ex.getMessage());
        }
    }
}
