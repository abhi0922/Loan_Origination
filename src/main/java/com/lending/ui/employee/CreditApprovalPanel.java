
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

public class CreditApprovalPanel extends JPanel {

    private final User employee;
    private final ReviewService reviewService = new ReviewService();
    private final DefaultTableModel model;
    private final JTable table;

    public CreditApprovalPanel(User employee) {
        this.employee = employee;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Credit Approval Queue");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Application ID", "Customer ID", "Loan Type",
                        "Amount", "Tenure", "EMI", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton profileButton = new JButton("View Customer Profile");
        JButton approveButton = new JButton("Approve");
        JButton rejectButton = new JButton("Reject");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(refreshButton);
        buttons.add(profileButton);
        buttons.add(approveButton);
        buttons.add(rejectButton);

        add(buttons, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadApplications());
        profileButton.addActionListener(e -> viewCustomerProfile());
        approveButton.addActionListener(e -> updateStatus(true));
        rejectButton.addActionListener(e -> updateStatus(false));

        loadApplications();
    }

    private void loadApplications() {
        model.setRowCount(0);

        try {
            List<LoanApplication> applications =
                    reviewService.getCreditApprovalQueue(employee);

            for (LoanApplication loan : applications) {
                model.addRow(new Object[]{
                        loan.getApplicationId(),
                        loan.getUserId(),
                        loan.getLoanType(),
                        "₹" + loan.getLoanAmount(),
                        loan.getTenureMonths(),
                        "₹" + loan.getMonthlyEmi(),
                        loan.getStatus()
                });
            }

        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage());
        }
    }

    private void viewCustomerProfile() {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an application.");
            return;
        }

        int userId = (int) model.getValueAt(selectedRow, 1);

        try {
            CustomerProfile profile =
                    reviewService.getCustomerProfileForCreditApproval(
                            employee, userId);

            if (profile == null) {
                JOptionPane.showMessageDialog(this,
                        "Customer profile not found.");
                return;
            }

            String details = """
                    CUSTOMER PROFILE

                    Customer ID: %d
                    Date of Birth: %s
                    Address: %s
                    Annual Income: ₹%s
                    Employment Type: %s

                    KYC DETAILS

                    Document Type: %s
                    KYC Status: %s
                    """.formatted(
                    userId,
                    profile.getDateOfBirth(),
                    profile.getAddress(),
                    profile.getAnnualIncome(),
                    profile.getEmploymentType(),
                    profile.getKycDocumentType(),
                    profile.getKycStatus()
            );

            JTextArea textArea = new JTextArea(details);
            textArea.setEditable(false);
            textArea.setFont(new Font("Arial", Font.PLAIN, 15));
            textArea.setMargin(new Insets(15, 15, 15, 15));

            JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(textArea),
                    "Customer Profile",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error loading customer profile: " + ex.getMessage());
        }
    }

    private void updateStatus(boolean approve) {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an application.");
            return;
        }

        int applicationId = (int) model.getValueAt(selectedRow, 0);

        int choice = JOptionPane.showConfirmDialog(
                this,
                approve ? "Give final credit approval?"
                        : "Reject this loan application?",
                "Confirm Decision",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) return;

        try {
            boolean success = approve
                    ? reviewService.approveCredit(employee, applicationId)
                    : reviewService.rejectCredit(employee, applicationId);

            if (success) {
                JOptionPane.showMessageDialog(this,
                        approve ? "Loan approved successfully!"
                                : "Loan rejected successfully!");
                loadApplications();
            }

        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage());
        }
    }
}
