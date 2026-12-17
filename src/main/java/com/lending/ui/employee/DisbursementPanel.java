
package com.lending.ui.employee;

import com.lending.model.User;
import com.lending.model.LoanApplication;
import com.lending.service.DisbursementService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class DisbursementPanel extends JPanel {

    private final User employee;
    private final DisbursementService service = new DisbursementService();
    private final DefaultTableModel model;
    private final JTable table;

    public DisbursementPanel(User employee) {
        this.employee = employee;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Loan Disbursement");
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

        JButton disburseButton = new JButton("Disburse Loan");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(refreshButton);
        buttons.add(disburseButton);
        add(buttons, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadLoans());
        disburseButton.addActionListener(e -> disburseLoan());

        loadLoans();
    }

    private void loadLoans() {
        model.setRowCount(0);

        try {
            List<LoanApplication> loans =
                    service.getApprovedLoans(employee);
            System.out.println("Approved loans found: " + loans.size());

            for (LoanApplication loan : loans) {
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

    private void disburseLoan() {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an approved loan.");
            return;
        }

        int applicationId =
                (int) model.getValueAt(selectedRow, 0);

        String reference = JOptionPane.showInputDialog(
                this, "Enter transaction reference:");

        if (reference == null || reference.isBlank()) {
            return;
        }

        try {
            boolean success = service.disburseLoan(
                    employee, applicationId, reference);

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Loan disbursed successfully!");
                loadLoans();
            }

        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage());
        }
    }
}
