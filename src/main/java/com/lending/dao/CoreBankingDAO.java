
package com.lending.dao;

import com.lending.config.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CoreBankingDAO {

    public int pushDisbursedLoans() throws SQLException {

        String findSql = """
                SELECT l.application_id
                FROM loan_applications l
                JOIN customer_profiles cp ON l.user_id = cp.user_id
                WHERE l.status = 'DISBURSED'
                AND cp.kyc_status = 'VERIFIED'
                AND cp.kyc_document_number IS NOT NULL
                AND NOT EXISTS (
                    SELECT 1 FROM ng_core_banking n
                    WHERE n.application_id = l.application_id
                )
                """;

        List<Integer> applicationIds = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(findSql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                applicationIds.add(rs.getInt("application_id"));
            }
        }

        int processed = 0;

        for (int applicationId : applicationIds) {
            if (pushOneLoan(applicationId)) {
                processed++;
            }
        }

        return processed;
    }

    private boolean pushOneLoan(int applicationId) throws SQLException {

        String selectSql = """
                SELECT l.user_id, l.loan_amount,
                       u.full_name, cp.address, cp.date_of_birth,
                       cp.kyc_document_type,
                       cp.kyc_document_number,
                       cp.kyc_status,
                       d.amount AS disbursed_amount,
                       d.disbursed_at
                FROM loan_applications l
                JOIN users u ON l.user_id = u.user_id
                JOIN customer_profiles cp ON l.user_id = cp.user_id
                JOIN disbursements d
                    ON l.application_id = d.application_id
                WHERE l.application_id = ?
                AND l.status = 'DISBURSED'
                AND cp.kyc_status = 'VERIFIED'
                AND cp.kyc_document_number IS NOT NULL
                FOR UPDATE
                """;

        String updateStatusSql = """
                UPDATE loan_applications
                SET status = 'CORE_BANKING_PUSH'
                WHERE application_id = ? AND status = 'DISBURSED'
                """;

        String insertSql = """
                INSERT INTO ng_core_banking
                (customer_id, application_id, customer_name,
                 address, dob, kyc_details, approved_amount,
                 disbursed_amount, disbursed_date)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        String exitSql = """
                UPDATE loan_applications
                SET status = 'EXIT'
                WHERE application_id = ?
                AND status = 'CORE_BANKING_PUSH'
                """;

        String alertSql = """
                INSERT INTO alerts (user_id, message)
                SELECT ?, ?
                WHERE NOT EXISTS (
                    SELECT 1 FROM alerts
                    WHERE user_id = ? AND message = ?
                )
                """;

        String auditSql = """
                INSERT INTO audit_logs (user_id, action, details)
                VALUES (NULL, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int userId;
                String customerName;
                String address;
                Date dob;
                String kycDetails;
                java.math.BigDecimal approvedAmount;
                java.math.BigDecimal disbursedAmount;
                Timestamp disbursedDate;

                try (PreparedStatement ps =
                             con.prepareStatement(selectSql)) {

                    ps.setInt(1, applicationId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        userId = rs.getInt("user_id");
                        customerName = rs.getString("full_name");
                        address = rs.getString("address");
                        dob = rs.getDate("date_of_birth");

                        String documentType =
                                rs.getString("kyc_document_type");

                        String documentNumber =
                                rs.getString("kyc_document_number");

                        String kycStatus =
                                rs.getString("kyc_status");

                        if (!"VERIFIED".equals(kycStatus)
                                || documentNumber == null
                                || documentNumber.isBlank()) {
                            con.rollback();
                            return false;
                        }

                        kycDetails = documentType + ": " + documentNumber;

                        approvedAmount =
                                rs.getBigDecimal("loan_amount");

                        disbursedAmount =
                                rs.getBigDecimal("disbursed_amount");

                        disbursedDate =
                                rs.getTimestamp("disbursed_at");
                    }
                }

                try (PreparedStatement ps =
                             con.prepareStatement(updateStatusSql)) {

                    ps.setInt(1, applicationId);

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps =
                             con.prepareStatement(insertSql)) {

                    ps.setInt(1, userId);
                    ps.setInt(2, applicationId);
                    ps.setString(3, customerName);
                    ps.setString(4, address);
                    ps.setDate(5, dob);
                    ps.setString(6, kycDetails);
                    ps.setBigDecimal(7, approvedAmount);
                    ps.setBigDecimal(8, disbursedAmount);
                    ps.setTimestamp(9, disbursedDate);

                    ps.executeUpdate();
                }

                try (PreparedStatement ps =
                             con.prepareStatement(exitSql)) {

                    ps.setInt(1, applicationId);

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException(
                                "Could not move application to EXIT");
                    }
                }

                // Customer notification
                String message = "Your loan application #" + applicationId
                        + " has been successfully transferred to Core Banking.";

                try (PreparedStatement alertPs =
                             con.prepareStatement(alertSql)) {

                    alertPs.setInt(1, userId);
                    alertPs.setString(2, message);
                    alertPs.setInt(3, userId);
                    alertPs.setString(4, message);

                    alertPs.executeUpdate();
                }

                // System audit log
                try (PreparedStatement auditPs =
                             con.prepareStatement(auditSql)) {

                    auditPs.setString(1, "CORE_BANKING_TRANSFERRED");
                    auditPs.setString(2,
                            "Application ID: " + applicationId
                                    + ", Customer ID: " + userId
                                    + ", Amount: " + disbursedAmount);

                    auditPs.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }
        }
    }
}
