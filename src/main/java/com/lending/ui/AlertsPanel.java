
package com.lending.ui;

import com.lending.model.Alert;
import com.lending.model.User;
import com.lending.service.AlertService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class AlertsPanel extends JPanel {

    private final User user;
    private final AlertService alertService = new AlertService();
    private final DefaultTableModel model;
    private final JTable table;

    public AlertsPanel(User user) {
        this.user = user;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("My Alerts");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Alert ID", "Message", "Date & Time", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        JButton markReadButton = new JButton("Mark as Read");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(refreshButton);
        buttons.add(markReadButton);

        add(buttons, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadAlerts());
        markReadButton.addActionListener(e -> markSelectedAsRead());

        loadAlerts();
    }

    private void loadAlerts() {
        model.setRowCount(0);

        try {
            List<Alert> alerts =
                    alertService.getAlertsForUser(user.getUserId());

            for (Alert alert : alerts) {
                model.addRow(new Object[]{
                        alert.getAlertId(),
                        alert.getMessage(),
                        alert.getCreatedAt() == null
                                ? ""
                                : alert.getCreatedAt().toString(),
                        alert.isRead() ? "Read" : "Unread"
                });
            }

            if (alerts.isEmpty()) {
                model.addRow(new Object[]{
                        "", "No alerts available", "", ""
                });
            }

        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this, "Error loading alerts: " + ex.getMessage()
            );
        }
    }

    private void markSelectedAsRead() {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select an alert."
            );
            return;
        }

        Object value = model.getValueAt(selectedRow, 0);

        if (!(value instanceof Integer)) {
            return;
        }

        int alertId = (int) value;

        try {
            boolean success = alertService.markAsRead(
                    alertId, user.getUserId()
            );

            if (success) {
                JOptionPane.showMessageDialog(
                        this, "Alert marked as read."
                );
                loadAlerts();
            } else {
                JOptionPane.showMessageDialog(
                        this, "Alert could not be updated."
                );
            }

        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this, "Error: " + ex.getMessage()
            );
        }
    }
}
