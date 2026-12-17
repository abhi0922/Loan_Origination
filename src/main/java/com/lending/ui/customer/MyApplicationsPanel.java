
package com.lending.ui.customer;

import com.lending.model.User;
import com.lending.model.LoanApplication;
import com.lending.service.LoanService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MyApplicationsPanel extends JPanel {

    private final User user;
    private final LoanService loanService = new LoanService();
    private DefaultTableModel tableModel;

    public MyApplicationsPanel(User user) {
        this.user = user;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("My Applications");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        String[] columns = {
                "Application ID", "Loan Type", "Amount",
                "Tenure", "Monthly EMI", "Applied Date", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(30);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadApplications());

        add(refreshButton, BorderLayout.SOUTH);

        loadApplications();
    }

    private void loadApplications() {

        tableModel.setRowCount(0);

        try {
            List<LoanApplication> applications =
                    loanService.getCustomerApplications(user.getUserId());

            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("dd-MM-yyyy");

            for (LoanApplication loan : applications) {

                String appliedDate = loan.getAppliedAt() == null
                        ? "-"
                        : loan.getAppliedAt().format(formatter);

                tableModel.addRow(new Object[]{
                        loan.getApplicationId(),
                        loan.getLoanType(),
                        "₹" + loan.getLoanAmount(),
                        loan.getTenureMonths() + " months",
                        "₹" + loan.getMonthlyEmi(),
                        appliedDate,
                        loan.getStatus()
                });
            }

            if (applications.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this, "No applications found."
                );
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this, "Error loading applications: " + ex.getMessage()
            );
        }
    }
}
