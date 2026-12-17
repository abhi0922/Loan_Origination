
package com.lending.ui.admin;

import com.lending.config.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminApplicationsPanel extends JPanel {

    private final DefaultTableModel model;
    private final JTable table;

    public AdminApplicationsPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("All Loan Applications");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{
                        "Application ID", "Customer", "Email",
                        "Loan Type", "Amount", "Tenure",
                        "Monthly EMI", "Status", "Applied At"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadApplications());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(refreshButton);
        add(bottom, BorderLayout.SOUTH);

        loadApplications();
    }

    private void loadApplications() {
        model.setRowCount(0);

        String sql = """
                SELECT la.application_id, u.full_name, u.email,
                       la.loan_type, la.loan_amount,
                       la.tenure_months, la.monthly_emi,
                       la.status, la.applied_at
                FROM loan_applications la
                JOIN users u ON la.user_id = u.user_id
                ORDER BY la.applied_at DESC
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("application_id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("loan_type"),
                        "₹" + rs.getBigDecimal("loan_amount"),
                        rs.getInt("tenure_months") + " months",
                        "₹" + rs.getBigDecimal("monthly_emi"),
                        rs.getString("status"),
                        rs.getTimestamp("applied_at")
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load applications: " + ex.getMessage());
        }
    }
}
