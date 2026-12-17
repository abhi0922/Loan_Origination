
package com.lending.dao;

import com.lending.config.DBConnection;
import com.lending.model.AuditLog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuditLogDAO {

    public boolean save(AuditLog log) throws SQLException {

        String sql = """
                INSERT INTO audit_logs (user_id, action, details)
                VALUES (?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (log.getUserId() > 0) {
                ps.setInt(1, log.getUserId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }

            ps.setString(2, log.getAction());
            ps.setString(3, log.getDetails());

            return ps.executeUpdate() > 0;
        }
    }

    public List<AuditLog> getAllLogs() throws SQLException {

        List<AuditLog> logs = new ArrayList<>();

        String sql = """
                SELECT log_id, user_id, action, details, created_at
                FROM audit_logs
                ORDER BY created_at DESC
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                AuditLog log = new AuditLog();

                log.setLogId(rs.getInt("log_id"));

                int userId = rs.getInt("user_id");
                log.setUserId(rs.wasNull() ? 0 : userId);

                log.setAction(rs.getString("action"));
                log.setDetails(rs.getString("details"));

                Timestamp timestamp = rs.getTimestamp("created_at");

                if (timestamp != null) {
                    log.setCreatedAt(timestamp.toLocalDateTime());
                }

                logs.add(log);
            }
        }

        return logs;
    }
}
