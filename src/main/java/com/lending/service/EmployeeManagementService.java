
package com.lending.service;

import com.lending.dao.UserDAO;
import com.lending.model.User;
import com.lending.model.UserRole;
import com.lending.model.EmployeeType;
import com.lending.util.PasswordUtil;
import com.lending.util.ValidationUtil;

import java.sql.SQLException;

public class EmployeeManagementService {

    private final UserDAO userDAO = new UserDAO();
    private final AuthorizationService authorizationService =
            new AuthorizationService();
    private final AuditService auditService = new AuditService();

    public boolean createEmployee(
            User admin,
            User employee,
            EmployeeType employeeType) throws SQLException {

        authorizationService.requireRole(admin, UserRole.ADMIN);

        if (employee == null ||
                employeeType == null ||
                !ValidationUtil.isNotEmpty(employee.getFullName()) ||
                !ValidationUtil.isValidEmail(employee.getEmail()) ||
                !ValidationUtil.isValidMobile(employee.getMobile()) ||
                !ValidationUtil.isNotEmpty(employee.getPassword())) {

            throw new IllegalArgumentException("Invalid employee details");
        }

        if (userDAO.findByEmail(employee.getEmail()) != null) {
            throw new IllegalArgumentException("Email already registered");
        }

        employee.setRole(UserRole.EMPLOYEE.name());
        employee.setEmployeeType(employeeType);
        employee.setPassword(
                PasswordUtil.hashPassword(employee.getPassword())
        );

        boolean success = userDAO.save(employee);

        if (success) {
            auditService.logActivity(
                    admin.getUserId(),
                    "EMPLOYEE_CREATED",
                    "Employee: " + employee.getFullName()
                            + ", Employee Type: " + employeeType
            );
        }

        return success;
    }
}
