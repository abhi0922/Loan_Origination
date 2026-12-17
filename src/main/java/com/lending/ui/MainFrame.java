
package com.lending.ui;

import com.lending.model.User;
import com.lending.model.UserRole;
import com.lending.model.EmployeeType;
import com.lending.ui.admin.EmployeeManagementPanel;
import com.lending.ui.employee.ReviewQueuePanel;
import com.lending.ui.customer.CustomerProfilePanel;
import com.lending.ui.customer.LoanApplicationPanel;
import com.lending.ui.customer.MyApplicationsPanel;
import com.lending.ui.employee.CreditApprovalPanel;
import com.lending.ui.employee.DisbursementPanel;
import com.lending.ui.admin.AdminDashboardPanel;
import com.lending.ui.admin.AdminApplicationsPanel;
import com.lending.ui.admin.CustomerManagementPanel;
import com.lending.ui.admin.ReportsPanel;
import com.lending.model.AuditLog;
import com.lending.service.AuditService;
import java.sql.SQLException;
import com.lending.ui.admin.AuditLogsPanel;
import com.lending.ui.AlertsPanel;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final User loggedInUser;

    public MainFrame(User user) {

        this.loggedInUser = user;

        setTitle("Mini Loan Origination System");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        JLabel title = new JLabel("Mini Loan Origination System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel userLabel = new JLabel(
                "Welcome, " + user.getFullName()
                        + " | " + user.getRole()
        );

        topBar.add(title, BorderLayout.WEST);
        topBar.add(userLabel, BorderLayout.EAST);

        // Role-based menu
        String[] menuItems = getMenuItems(user);

        // Main content
        CardLayout cardLayout = new CardLayout();
        JPanel content = new JPanel(cardLayout);

        if (UserRole.ADMIN.name().equals(user.getRole())) {
            content.add(new AdminDashboardPanel(), "Dashboard");
        } else {
            JPanel dashboardPanel = new JPanel();
            dashboardPanel.add(new JLabel("Welcome to Dashboard"));
            content.add(dashboardPanel, "Dashboard");
        }

        for (String item : menuItems) {

            if (item.equals("Employee Management") &&
                    UserRole.ADMIN.name().equals(user.getRole())) {

                content.add(new EmployeeManagementPanel(user), item);

            } else if (item.equals("Review Queue") &&
                    user.getEmployeeType() == EmployeeType.REVIEWER) {

                content.add(new ReviewQueuePanel(user), item);

            } else if (item.equals("My Profile") &&
                    UserRole.CUSTOMER.name().equals(user.getRole())) {

                content.add(new CustomerProfilePanel(user), item);

            } else if (item.equals("Apply for Loan") &&
                    UserRole.CUSTOMER.name().equals(user.getRole())) {
                content.add(new LoanApplicationPanel(user), item);
            } else if (item.equals("My Applications") &&
                UserRole.CUSTOMER.name().equals(user.getRole())) {
            content.add(new MyApplicationsPanel(user), item);
            }
            else if (item.equals("Credit Approval") &&
                    user.getEmployeeType() == EmployeeType.CREDIT_APPROVER) {

                content.add(new CreditApprovalPanel(user), item);
            }
            else if (item.equals("Disbursement") &&
                    user.getEmployeeType() == EmployeeType.DISBURSEMENT_OFFICER) {

                content.add(new DisbursementPanel(user), item);
            }
            else if (item.equals("Loan Applications") &&
                    UserRole.ADMIN.name().equals(user.getRole())) {

                content.add(new AdminApplicationsPanel(), item);
            }
            else if (item.equals("Customers") &&
                    UserRole.ADMIN.name().equals(user.getRole())) {

                content.add(new CustomerManagementPanel(), item);
            }
            else if (item.equals("Reports") &&
                    UserRole.ADMIN.name().equals(user.getRole())) {

                content.add(new ReportsPanel(), item);
            }
            else if (item.equals("Audit Logs") &&
                    UserRole.ADMIN.name().equals(user.getRole())) {

                content.add(new AuditLogsPanel(), item);
            }
            else if (item.equals("Alerts")) {
                content.add(new AlertsPanel(user), item);
            }
            else if (!item.equals("Dashboard") &&
                    !item.equals("Logout")) {

                JPanel panel = new JPanel();
                panel.add(new JLabel(item));
                content.add(panel, item);
            }
        }

        // Sidebar
        SidebarPanel sidebar = new SidebarPanel(menuItems);

        for (Component component : sidebar.getComponents()) {

            if (component instanceof JButton button) {

                button.addActionListener(e -> {

                    String selected = button.getText();

                    if (selected.equals("Logout")) {

                        try {
                            AuditLog log = new AuditLog();
                            log.setUserId(user.getUserId());
                            log.setAction("LOGOUT");
                            log.setDetails(
                                    user.getFullName() + " logged out successfully"
                            );

                            new AuditService().logActivity(log);

                        } catch (SQLException ex) {
                            ex.printStackTrace();
                        }

                        new LoginFrame().setVisible(true);
                        dispose();
                    } else {
                        cardLayout.show(content, selected);
                    }
                });
            }
        }

        add(topBar, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
    }

    private String[] getMenuItems(User user) {

        if (UserRole.CUSTOMER.name().equals(user.getRole())) {
            return new String[]{
                    "Dashboard",
                    "My Profile",
                    "Apply for Loan",
                    "My Applications",
                    "Alerts",
                    "Logout"
            };
        }

        if (UserRole.ADMIN.name().equals(user.getRole())) {
            return new String[]{
                    "Dashboard",
                    "Employee Management",
                    "Loan Applications",
                    "Customers",
                    "Reports",
                    "Audit Logs",
                    "Alerts",
                    "Logout"
            };
        }

        if (UserRole.EMPLOYEE.name().equals(user.getRole())) {

            EmployeeType type = user.getEmployeeType();



            if (type == EmployeeType.REVIEWER) {
                return new String[]{
                        "Dashboard",
                        "Review Queue",
                        "Alerts",
                        "Logout"
                };
            }

            if (type == EmployeeType.CREDIT_APPROVER) {
                return new String[]{
                        "Dashboard",
                        "Credit Approval",
                        "Alerts",
                        "Logout"
                };
            }

            if (type == EmployeeType.DISBURSEMENT_OFFICER) {
                return new String[]{
                        "Dashboard",
                        "Disbursement",
                        "Alerts",
                        "Logout"
                };
            }
        }

        return new String[]{"Dashboard", "Logout"};
    }
}
