
package com.lending.dao;

import com.lending.config.DBConnection;
import com.lending.model.Alert;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlertDAO {

    public boolean save(Alert alert) throws SQLException {
        String sql = """
                INSERT INTO alerts (user_id, message, is_read)
                VALUES (?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, alert.getUserId());
            ps.setString(2, alert.getMessage());
            ps.setBoolean(3, alert.isRead());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean existsByUserIdAndMessage(int userId, String message)
            throws SQLException {

        String sql = """
                SELECT COUNT(*) FROM alerts
                WHERE user_id = ? AND message = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, message);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public List<Alert> findByUserId(int userId) throws SQLException {
        List<Alert> alerts = new ArrayList<>();

        String sql = """
                SELECT alert_id, user_id, message, is_read, created_at
                FROM alerts
                WHERE user_id = ?
                ORDER BY created_at DESC
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Alert alert = new Alert();

                    alert.setAlertId(rs.getInt("alert_id"));
                    alert.setUserId(rs.getInt("user_id"));
                    alert.setMessage(rs.getString("message"));
                    alert.setRead(rs.getBoolean("is_read"));

                    Timestamp timestamp = rs.getTimestamp("created_at");
                    if (timestamp != null) {
                        alert.setCreatedAt(timestamp.toLocalDateTime());
                    }

                    alerts.add(alert);
                }
            }
        }

        return alerts;
    }

    public boolean markAsRead(int alertId, int userId) throws SQLException {
        String sql = """
                UPDATE alerts
                SET is_read = 1
                WHERE alert_id = ? AND user_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, alertId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        }
    }
}
