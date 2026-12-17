
package com.lending.dao;

import com.lending.config.DBConnection;
import com.lending.model.User;
import com.lending.model.EmployeeType;
import java.util.ArrayList;
import java.util.List;

import java.sql.*;

public class UserDAO {

    public boolean save(User user) throws SQLException {

        String sql = """
                INSERT INTO users
                (full_name, email, mobile, password, role, employee_type)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getMobile());
            ps.setString(4, user.getPassword());
            ps.setString(5, user.getRole());

            if (user.getEmployeeType() == null) {
                ps.setNull(6, Types.VARCHAR);
            } else {
                ps.setString(6, user.getEmployeeType().name());
            }

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setUserId(rs.getInt(1));
                    }
                }
                return true;
            }
        }

        return false;
    }

    public User findByEmail(String email) throws SQLException {

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User();

                    user.setUserId(rs.getInt("user_id"));
                    user.setFullName(rs.getString("full_name"));
                    user.setEmail(rs.getString("email"));
                    user.setMobile(rs.getString("mobile"));
                    user.setPassword(rs.getString("password"));
                    user.setRole(rs.getString("role"));

                    String employeeType = rs.getString("employee_type");

                    if (employeeType != null) {
                        user.setEmployeeType(
                                EmployeeType.valueOf(employeeType)
                        );
                    }

                    return user;
                }
            }
        }

        return null;

    }
    public boolean existsByRole(String role) throws SQLException {

        String sql = "SELECT COUNT(*) FROM users WHERE role = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, role);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }
    public User findById(int userId) throws SQLException {

        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User();

                    user.setUserId(rs.getInt("user_id"));
                    user.setFullName(rs.getString("full_name"));
                    user.setEmail(rs.getString("email"));
                    user.setMobile(rs.getString("mobile"));
                    user.setRole(rs.getString("role"));

                    return user;
                }
            }
        }

        return null;
    }

    public List<User> findByEmployeeType(EmployeeType type)
            throws SQLException {

        List<User> employees = new ArrayList<>();

        String sql = """
            SELECT * FROM users
            WHERE role = 'EMPLOYEE' AND employee_type = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, type.name());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    User user = new User();

                    user.setUserId(rs.getInt("user_id"));
                    user.setFullName(rs.getString("full_name"));
                    user.setEmail(rs.getString("email"));
                    user.setMobile(rs.getString("mobile"));
                    user.setRole(rs.getString("role"));
                    user.setEmployeeType(type);

                    employees.add(user);
                }
            }
        }

        return employees;
    }
    public List<User> findByRole(String role) throws SQLException {

        List<User> users = new ArrayList<>();

        String sql = "SELECT * FROM users WHERE role = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, role);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    User user = new User();

                    user.setUserId(rs.getInt("user_id"));
                    user.setFullName(rs.getString("full_name"));
                    user.setEmail(rs.getString("email"));
                    user.setMobile(rs.getString("mobile"));
                    user.setRole(rs.getString("role"));

                    users.add(user);
                }
            }
        }

        return users;
    }
}
