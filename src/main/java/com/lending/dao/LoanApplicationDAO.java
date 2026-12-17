
package com.lending.dao;

import com.lending.config.DBConnection;
import com.lending.model.LoanApplication;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoanApplicationDAO {

    public boolean save(LoanApplication loan) throws SQLException {

        String sql = """
                INSERT INTO loan_applications
                (user_id, loan_type, loan_amount, tenure_months,
                 interest_rate, monthly_emi, status, branch_name, branch_code)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, loan.getUserId());
            ps.setString(2, loan.getLoanType());
            ps.setBigDecimal(3, loan.getLoanAmount());
            ps.setInt(4, loan.getTenureMonths());
            ps.setBigDecimal(5, loan.getInterestRate());
            ps.setBigDecimal(6, loan.getMonthlyEmi());
            ps.setString(7, loan.getStatus());
            ps.setString(8, loan.getBranchName());
            ps.setString(9, loan.getBranchCode());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        loan.setApplicationId(rs.getInt(1));
                    }
                }
                return true;
            }
        }

        return false;
    }

    public List<LoanApplication> findByStatus(String status)
            throws SQLException {

        List<LoanApplication> applications = new ArrayList<>();

        String sql = """
                SELECT * FROM loan_applications
                WHERE status = ?
                ORDER BY applied_at ASC
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    applications.add(mapLoan(rs));
                }
            }
        }

        return applications;
    }

    public List<LoanApplication> findByUserId(int userId)
            throws SQLException {

        List<LoanApplication> applications = new ArrayList<>();

        String sql = """
                SELECT * FROM loan_applications
                WHERE user_id = ?
                ORDER BY applied_at DESC
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    applications.add(mapLoan(rs));
                }
            }
        }

        return applications;
    }

    public LoanApplication findById(int applicationId)
            throws SQLException {

        String sql = """
                SELECT * FROM loan_applications
                WHERE application_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, applicationId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapLoan(rs);
                }
            }
        }

        return null;
    }

    public boolean updateStatus(int applicationId, String status)
            throws SQLException {

        String sql = """
                UPDATE loan_applications
                SET status = ?
                WHERE application_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, applicationId);

            return ps.executeUpdate() > 0;
        }
    }

    private LoanApplication mapLoan(ResultSet rs) throws SQLException {

        LoanApplication loan = new LoanApplication();

        loan.setApplicationId(rs.getInt("application_id"));
        loan.setUserId(rs.getInt("user_id"));
        loan.setLoanType(rs.getString("loan_type"));
        loan.setLoanAmount(rs.getBigDecimal("loan_amount"));
        loan.setTenureMonths(rs.getInt("tenure_months"));
        loan.setInterestRate(rs.getBigDecimal("interest_rate"));
        loan.setMonthlyEmi(rs.getBigDecimal("monthly_emi"));
        loan.setStatus(rs.getString("status"));

        loan.setBranchName(rs.getString("branch_name"));
        loan.setBranchCode(rs.getString("branch_code"));

        Timestamp timestamp = rs.getTimestamp("applied_at");

        if (timestamp != null) {
            loan.setAppliedAt(timestamp.toLocalDateTime());
        }

        return loan;
    }
}
