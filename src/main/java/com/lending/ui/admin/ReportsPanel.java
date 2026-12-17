
package com.lending.ui.admin;

import com.lending.dao.ReportDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ReportsPanel extends JPanel {

    private final ReportDAO reportDAO = new ReportDAO();

    private final JLabel totalDisbursedLabel =
            new JLabel("Total Amount Disbursed: ₹0.00");

    private final JLabel statusSummaryLabel =
            new JLabel("Application Status Summary: Loading...");

    public ReportsPanel() {

        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Loan Reports");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JPanel header = new JPanel(new BorderLayout(5, 8));

        JPanel summaryPanel = new JPanel(new GridLayout(2, 1, 5, 5));

        totalDisbursedLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 16));

        statusSummaryLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));

        summaryPanel.add(totalDisbursedLabel);
        summaryPanel.add(statusSummaryLabel);

        header.add(title, BorderLayout.NORTH);
        header.add(summaryPanel, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Application Register", createApplicationTab());
        tabs.addTab("Product Pipeline", createPipelineTab());
        tabs.addTab("Disbursements", createDisbursementTab());
        tabs.addTab("Overdue Reviews", createOverdueTab());
        tabs.addTab("No Disbursement", createNoDisbursementTab());
        tabs.addTab("Repeat Applicants", createRepeatApplicantsTab());

        add(tabs, BorderLayout.CENTER);

        loadSummary();
    }

    // REPORT 1: APPLICATION REGISTER

    private JPanel createApplicationTab() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JComboBox<String> productFilter = new JComboBox<>(
                new String[]{"ALL", "PERSONAL", "EDUCATION"});

        JComboBox<String> statusFilter = new JComboBox<>(
                new String[]{
                        "ALL",
                        "UNDER_REVIEW",
                        "CREDIT_APPROVAL_PENDING",
                        "APPROVED",
                        "DISBURSED",
                        "REJECTED",
                        "EXIT"
                });

        JTable table = new JTable(new DefaultTableModel());

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));

        filters.add(new JLabel("Product:"));
        filters.add(productFilter);
        filters.add(new JLabel("Status:"));
        filters.add(statusFilter);

        JButton refresh = new JButton("Apply Filters");

        filters.add(refresh);

        refresh.addActionListener(e -> runReport(
                table,
                new String[]{
                        "APPLICATION_NO", "CUSTOMER", "PRODUCT",
                        "AMOUNT", "EMI", "STATUS", "SUBMISSION_DATE"
                },
                () -> reportDAO.getApplicationRegister(
                        (String) productFilter.getSelectedItem(),
                        (String) statusFilter.getSelectedItem()
                )
        ));

        panel.add(filters, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        refresh.doClick();

        return panel;
    }

    // REPORT 2: PRODUCT PIPELINE

    private JPanel createPipelineTab() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JComboBox<String> viewFilter = new JComboBox<>(
                new String[]{
                        "Product and Status",
                        "Branch-wise Product Pipeline"
                });

        JTable table = new JTable(new DefaultTableModel());

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));

        filters.add(new JLabel("Report View:"));
        filters.add(viewFilter);

        JButton refresh = new JButton("Refresh");

        filters.add(refresh);

        refresh.addActionListener(e -> {

            if (viewFilter.getSelectedIndex() == 0) {

                runReport(
                        table,
                        new String[]{
                                "PRODUCT", "STATUS",
                                "APPLICATION_COUNT",
                                "TOTAL_REQUESTED_AMOUNT"
                        },
                        () -> reportDAO.getProductPipeline()
                );

            } else {

                runReport(
                        table,
                        new String[]{
                                "BRANCH_NAME", "BRANCH_CODE",
                                "PRODUCT", "STATUS",
                                "APPLICATION_COUNT",
                                "TOTAL_REQUESTED_AMOUNT"
                        },
                        () -> reportDAO.getBranchProductPipeline()
                );
            }
        });

        panel.add(filters, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        refresh.doClick();

        return panel;
    }

    // REPORT 3: DISBURSEMENT REPORTS

    private JPanel createDisbursementTab() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JTextField startDate = new JTextField(
                LocalDate.now().withDayOfMonth(1).toString(), 10);

        JTextField endDate = new JTextField(
                LocalDate.now().toString(), 10);

        JComboBox<String> grouping = new JComboBox<>(
                new String[]{
                        "Daily",
                        "Monthly",
                        "Quarterly",
                        "Branch-wise Daily"
                });

        JTable table = new JTable(new DefaultTableModel());

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));

        filters.add(new JLabel("From (YYYY-MM-DD):"));
        filters.add(startDate);

        filters.add(new JLabel("To (YYYY-MM-DD):"));
        filters.add(endDate);

        filters.add(new JLabel("Grouping:"));
        filters.add(grouping);

        JButton refresh = new JButton("Generate Report");

        filters.add(refresh);

        refresh.addActionListener(e -> {

            try {

                java.sql.Date from =
                        java.sql.Date.valueOf(startDate.getText().trim());

                java.sql.Date to =
                        java.sql.Date.valueOf(endDate.getText().trim());

                if (from.after(to)) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Start date cannot be after end date."
                    );
                    return;
                }

                int selected = grouping.getSelectedIndex();

                if (selected == 0) {

                    runReport(
                            table,
                            new String[]{
                                    "DISBURSEMENT_DATE",
                                    "DISBURSEMENT_COUNT",
                                    "TOTAL_DISBURSED"
                            },
                            () -> reportDAO.getDailyDisbursements(from, to)
                    );

                } else if (selected == 1) {

                    runReport(
                            table,
                            new String[]{
                                    "DISBURSEMENT_MONTH",
                                    "DISBURSEMENT_COUNT",
                                    "TOTAL_DISBURSED"
                            },
                            () -> reportDAO.getMonthlyDisbursements(from, to)
                    );

                } else if (selected == 2) {

                    runReport(
                            table,
                            new String[]{
                                    "DISBURSEMENT_QUARTER",
                                    "DISBURSEMENT_COUNT",
                                    "TOTAL_DISBURSED"
                            },
                            () -> reportDAO.getQuarterlyDisbursements(from, to)
                    );

                } else {

                    runReport(
                            table,
                            new String[]{
                                    "BRANCH_NAME", "BRANCH_CODE",
                                    "DISBURSEMENT_DATE",
                                    "DISBURSEMENT_COUNT",
                                    "TOTAL_DISBURSED"
                            },
                            () -> reportDAO.getBranchWiseDisbursements(
                                    from, to)
                    );
                }

            } catch (IllegalArgumentException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Enter valid dates in YYYY-MM-DD format."
                );
            }
        });

        panel.add(filters, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        refresh.doClick();

        return panel;
    }

    // REPORT 4: OVERDUE REVIEWS

    private JPanel createOverdueTab() {

        return createSimpleTab(
                new String[]{
                        "APPLICATION_NO", "CUSTOMER",
                        "AMOUNT", "DAYS_WAITING"
                },
                () -> reportDAO.getOverdueReviews()
        );
    }

    // REPORT 5: CUSTOMERS WITHOUT DISBURSEMENT

    private JPanel createNoDisbursementTab() {

        return createSimpleTab(
                new String[]{
                        "USER_ID", "CUSTOMER",
                        "EMAIL", "APPLICATION_COUNT"
                },
                () -> reportDAO.getCustomersWithoutDisbursement()
        );
    }

    // REPORT 6: REPEAT APPLICANTS

    private JPanel createRepeatApplicantsTab() {

        return createSimpleTab(
                new String[]{
                        "USER_ID", "CUSTOMER",
                        "APPLICATION_COUNT", "TOTAL_REQUESTED_AMOUNT"
                },
                () -> reportDAO.getRepeatApplicants()
        );
    }

    // Common table panel for simple reports

    private JPanel createSimpleTab(
            String[] columns,
            ReportLoader loader) {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JTable table = new JTable(new DefaultTableModel());

        JButton refresh = new JButton("Refresh Report");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.add(refresh);

        refresh.addActionListener(e ->
                runReport(table, columns, loader));

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        refresh.doClick();

        return panel;
    }

    // Common report loader

    private void runReport(
            JTable table,
            String[] columns,
            ReportLoader loader) {

        try {

            List<Map<String, Object>> rows = loader.load();

            DefaultTableModel model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (Map<String, Object> row : rows) {

                Object[] values = new Object[columns.length];


                for (int i = 0; i < columns.length; i++) {
                    values[i] = null;

                    for (Map.Entry<String, Object> entry : row.entrySet()) {
                        if (entry.getKey().equalsIgnoreCase(columns[i])) {
                            values[i] = entry.getValue();
                            break;
                        }
                    }
                }


                model.addRow(values);
            }

            table.setModel(model);
            table.setRowHeight(28);

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load report: " + ex.getMessage(),
                    "Report Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Existing dashboard summary

    private void loadSummary() {

        try {

            BigDecimal total = reportDAO.getTotalDisbursedAmount();

            totalDisbursedLabel.setText(
                    "Total Amount Disbursed: ₹" + total
            );

            List<Map<String, Object>> statuses =
                    reportDAO.getStatusSummary();

            StringBuilder summary =
                    new StringBuilder("Applications by Status: ");

            for (Map<String, Object> row : statuses) {

                summary.append(row.get("status"))
                        .append(": ")
                        .append(row.get("total"))
                        .append("   |   ");
            }

            statusSummaryLabel.setText(summary.toString());

        } catch (SQLException ex) {

            statusSummaryLabel.setText(
                    "Unable to load dashboard summary."
            );
        }
    }

    @FunctionalInterface
    private interface ReportLoader {
        List<Map<String, Object>> load() throws SQLException;
    }
}
