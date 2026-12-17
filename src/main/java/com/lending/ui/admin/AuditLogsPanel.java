
package com.lending.ui.admin;

import com.lending.dao.AuditLogDAO;
import com.lending.model.AuditLog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AuditLogsPanel extends JPanel {

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{
                    "Log ID",
                    "User ID",
                    "Action",
                    "Details",
                    "Date & Time"
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);

    public AuditLogsPanel() {

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Audit Logs");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadLogs());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(refreshButton, BorderLayout.EAST);

        table.setRowHeight(28);
        table.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(table);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        loadLogs();
    }

    private void loadLogs() {

        model.setRowCount(0);

        try {
            List<AuditLog> logs = auditLogDAO.getAllLogs();

            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

            for (AuditLog log : logs) {

                String dateTime = log.getCreatedAt() == null
                        ? ""
                        : log.getCreatedAt().format(formatter);

                model.addRow(new Object[]{
                        log.getLogId(),
                        log.getUserId() == 0 ? "System/Unknown" : log.getUserId(),
                        log.getAction(),
                        log.getDetails(),
                        dateTime
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load audit logs: " + ex.getMessage()
            );
        }
    }
}
