
package com.lending.service;

import com.lending.model.User;
import com.lending.model.UserRole;
import com.lending.model.EmployeeType;

public class AuthorizationService {

    public void requireRole(User user, UserRole requiredRole) {

        if (user == null ||
                requiredRole == null ||
                !requiredRole.name().equals(user.getRole())) {

            throw new SecurityException("Access denied!");
        }
    }

    // Check employee type
    public void requireEmployeeType(User user, EmployeeType requiredType) {

        if (user == null ||
                !UserRole.EMPLOYEE.name().equals(user.getRole()) ||
                user.getEmployeeType() != requiredType) {

            throw new SecurityException("Employee access denied!");
        }
    }

    public boolean isAdmin(User user) {
        return user != null &&
                UserRole.ADMIN.name().equals(user.getRole());
    }

    public boolean isCustomer(User user) {
        return user != null &&
                UserRole.CUSTOMER.name().equals(user.getRole());
    }

    public boolean isEmployee(User user) {
        return user != null &&
                UserRole.EMPLOYEE.name().equals(user.getRole());
    }

    public boolean isEmployeeType(User user, EmployeeType type) {
        return isEmployee(user) &&
                user.getEmployeeType() == type;
    }
}
