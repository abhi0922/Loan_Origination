package com.lending.dao;

import com.lending.config.DBConnection;
import com.lending.model.LoanStatusHistory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class LoanStatusHistoryDAO {

    public boolean save(LoanStatusHistory history) throws SQLException {

        String sql = """
                INSERT INTO loan_status_history
                (application_id, old_status, new_status, remarks, changed_by)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, history.getApplicationId());
            ps.setString(2, history.getOldStatus());
            ps.setString(3, history.getNewStatus());
            ps.setString(4, history.getRemarks());

            if (history.getChangedBy() > 0) {
                ps.setInt(5, history.getChangedBy());
            } else {
                ps.setNull(5, java.sql.Types.INTEGER);
            }

            return ps.executeUpdate() > 0;
        }
    }
}