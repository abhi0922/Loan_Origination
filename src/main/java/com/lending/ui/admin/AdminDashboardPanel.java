
package com.lending.ui.admin;

import com.lending.config.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AdminDashboardPanel extends JPanel {

    private final java.util.Map<String, JLabel> values =
            new java.util.LinkedHashMap<>();

    public AdminDashboardPanel() {

        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("Admin Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        add(title, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(2, 4, 15, 15));

        addCard(cards, "Total Customers");
        addCard(cards, "Total Employees");
        addCard(cards, "Total Applications");
        addCard(cards, "Under Review");
        addCard(cards, "Pending Credit Approval");
        addCard(cards, "Approved Loans");
        addCard(cards, "Disbursed Loans");
        addCard(cards, "Rejected Loans");

        add(cards, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        JLabel utilityStatus = new JLabel(
                "Automatic Utilities: Enabled"
        );
        utilityStatus.setFont(new Font("Segoe UI", Font.BOLD, 14));
        utilityStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel overdueStatus = new JLabel(
                "Overdue Review: Scheduled daily at 02:00"
        );
        overdueStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel coreBankingStatus = new JLabel(
                "Core Banking Push: Runs every 60 seconds"
        );
        coreBankingStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel refreshPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        JButton refreshButton = new JButton("Refresh Dashboard");
        refreshButton.addActionListener(e -> loadStatistics());

        refreshPanel.add(refreshButton);

        bottom.add(utilityStatus);
        bottom.add(Box.createVerticalStrut(8));
        bottom.add(overdueStatus);
        bottom.add(coreBankingStatus);
        bottom.add(Box.createVerticalStrut(10));
        bottom.add(refreshPanel);

        add(bottom, BorderLayout.SOUTH);

        loadStatistics();
    }

    private void addCard(JPanel panel, String name) {

        JPanel card = new JPanel(new BorderLayout(5, 15));

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(20, 15, 20, 15)
        ));

        JLabel heading = new JLabel(name);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel value = new JLabel("0", SwingConstants.CENTER);
        value.setFont(new Font("Segoe UI", Font.BOLD, 30));

        values.put(name, value);

        card.add(heading, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        panel.add(card);
    }

    private void loadStatistics() {

        try (Connection con = DBConnection.getConnection()) {

            setValue(con, "Total Customers",
                    "SELECT COUNT(*) FROM users WHERE role = 'CUSTOMER'");

            setValue(con, "Total Employees",
                    "SELECT COUNT(*) FROM users WHERE role = 'EMPLOYEE'");

            setValue(con, "Total Applications",
                    "SELECT COUNT(*) FROM loan_applications");

            setValue(con, "Under Review",
                    "SELECT COUNT(*) FROM loan_applications WHERE status = 'UNDER_REVIEW'");

            setValue(con, "Pending Credit Approval",
                    "SELECT COUNT(*) FROM loan_applications WHERE status = 'CREDIT_APPROVAL_PENDING'");

            setValue(con, "Approved Loans",
                    "SELECT COUNT(*) FROM loan_applications WHERE status = 'APPROVED'");

            setValue(con, "Disbursed Loans",
                    "SELECT COUNT(*) FROM loan_applications WHERE status IN ('DISBURSED', 'EXIT')");

            setValue(con, "Rejected Loans",
                    "SELECT COUNT(*) FROM loan_applications WHERE status = 'REJECTED'");

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this,
                    "Unable to load dashboard: " + ex.getMessage());
        }
    }

    private void setValue(
            Connection con, String name, String sql
    ) throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                values.get(name).setText(rs.getString(1));
            }
        }
    }
}
