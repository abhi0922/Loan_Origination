package com.lending.service;

import com.lending.dao.LoanStatusHistoryDAO;
import com.lending.config.DBConnection;
import com.lending.model.LoanStatusHistory;
import com.lending.model.LoanStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class LoanWorkflowService {

    private final LoanStatusHistoryDAO historyDAO =
            new LoanStatusHistoryDAO();

    public boolean updateStatus(
            int applicationId,
            LoanStatus oldStatus,
            LoanStatus newStatus,
            String remarks,
            int changedBy) throws SQLException {

        if (applicationId <= 0 || oldStatus == null || newStatus == null) {
            throw new IllegalArgumentException("Invalid status details");
        }

        boolean validTransition = switch (oldStatus) {
            case DRAFT -> newStatus == LoanStatus.UNDER_REVIEW
                    || newStatus == LoanStatus.REJECTED;
            case UNDER_REVIEW -> newStatus == LoanStatus.CREDIT_APPROVAL
                    || newStatus == LoanStatus.REJECTED;
            case CREDIT_APPROVAL -> newStatus == LoanStatus.APPROVED
                    || newStatus == LoanStatus.REJECTED;
            case APPROVED -> newStatus == LoanStatus.DISBURSED;
            case DISBURSED -> newStatus == LoanStatus.CORE_BANKING_PUSH;
            case CORE_BANKING_PUSH -> newStatus == LoanStatus.EXIT;
            default -> false;
        };

        if (!validTransition) {
            throw new IllegalArgumentException("Invalid loan status transition");
        }

        String sql = """
                UPDATE loan_applications
                SET status = ?
                WHERE application_id = ? AND status = ?
                """;

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, newStatus.name());
                ps.setInt(2, applicationId);
                ps.setString(3, oldStatus.name());

                if (ps.executeUpdate() != 1) {
                    con.rollback();
                    return false;
                }

                String historySql = """
                        INSERT INTO loan_status_history
                        (application_id, old_status, new_status, remarks, changed_by)
                        VALUES (?, ?, ?, ?, ?)
                        """;

                try (PreparedStatement history = con.prepareStatement(historySql)) {
                    history.setInt(1, applicationId);
                    history.setString(2, oldStatus.name());
                    history.setString(3, newStatus.name());
                    history.setString(4, remarks);

                    if (changedBy > 0) {
                        history.setInt(5, changedBy);
                    } else {
                        history.setNull(5, java.sql.Types.INTEGER);
                    }

                    history.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }
}