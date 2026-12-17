
package com.lending.service;

import com.lending.dao.UserDAO;
import com.lending.model.User;
import com.lending.model.UserRole;
import com.lending.model.EmployeeType;
import com.lending.util.PasswordUtil;
import com.lending.util.ValidationUtil;

import java.sql.SQLException;

public class AuthenticationService {

    private final UserDAO userDAO = new UserDAO();

    // Public registration: customers only
    public boolean register(User user) throws SQLException {

        if (user == null ||
                !ValidationUtil.isNotEmpty(user.getFullName()) ||
                !ValidationUtil.isValidEmail(user.getEmail()) ||
                !ValidationUtil.isValidMobile(user.getMobile()) ||
                !ValidationUtil.isNotEmpty(user.getPassword())) {
            throw new IllegalArgumentException("Invalid registration details");
        }

        if (userDAO.findByEmail(user.getEmail()) != null) {
            throw new IllegalArgumentException("Email already registered");
        }

        user.setPassword(PasswordUtil.hashPassword(user.getPassword()));
        user.setRole(UserRole.CUSTOMER.name());
        user.setEmployeeType(null);

        return userDAO.save(user);
    }

    // Common login
    public User login(String email, String password) throws SQLException {

        if (!ValidationUtil.isValidEmail(email) ||
                !ValidationUtil.isNotEmpty(password)) {
            return null;
        }

        User user = userDAO.findByEmail(email);

        if (user != null &&
                PasswordUtil.checkPassword(password, user.getPassword())) {
            return user;
        }

        return null;
    }

    // Customer login
    public User loginCustomer(String email, String password)
            throws SQLException {

        User user = login(email, password);

        if (user != null &&
                UserRole.CUSTOMER.name().equals(user.getRole())) {
            return user;
        }

        return null;
    }

    // Employee login
    public User loginEmployee(String email, String password)
            throws SQLException {

        User user = login(email, password);

        if (user != null &&
                UserRole.EMPLOYEE.name().equals(user.getRole()) &&
                user.getEmployeeType() != null) {
            return user;
        }

        return null;
    }

    // Admin login
    public User loginAdmin(String email, String password)
            throws SQLException {

        User user = login(email, password);

        if (user != null &&
                UserRole.ADMIN.name().equals(user.getRole())) {
            return user;
        }

        return null;
    }
    public boolean createAdmin(User admin) throws SQLException {

        if (admin == null ||
                !ValidationUtil.isNotEmpty(admin.getFullName()) ||
                !ValidationUtil.isValidEmail(admin.getEmail()) ||
                !ValidationUtil.isValidMobile(admin.getMobile()) ||
                !ValidationUtil.isNotEmpty(admin.getPassword())) {

            throw new IllegalArgumentException("Invalid admin details");
        }

        if (userDAO.existsByRole(UserRole.ADMIN.name())) {
            throw new IllegalArgumentException(
                    "Admin account already exists"
            );
        }

        if (userDAO.findByEmail(admin.getEmail()) != null) {
            throw new IllegalArgumentException("Email already registered");
        }

        admin.setRole(UserRole.ADMIN.name());
        admin.setEmployeeType(null);
        admin.setPassword(
                PasswordUtil.hashPassword(admin.getPassword())
        );

        return userDAO.save(admin);
    }
}
