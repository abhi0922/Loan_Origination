package com.lending.dao;

import com.lending.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class UtilityRunDAO {

    public void saveRun(
            String result,
            int applicationsProcessed,
            int alertsCreated,
            String errorMessage
    ) throws SQLException {

        String sql = """
                INSERT INTO utility_run
                (completed_at, result, applications_processed,
                 alerts_created, error_message)
                VALUES (CURRENT_TIMESTAMP, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, result);
            ps.setInt(2, applicationsProcessed);
            ps.setInt(3, alertsCreated);
            ps.setString(4, errorMessage);

            ps.executeUpdate();
        }
    }
}