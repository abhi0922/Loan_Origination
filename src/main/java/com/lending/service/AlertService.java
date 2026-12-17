
package com.lending.service;

import com.lending.dao.AlertDAO;
import com.lending.model.Alert;

import java.sql.SQLException;
import java.util.List;

public class AlertService {

    private final AlertDAO alertDAO = new AlertDAO();

    public boolean createAlert(Alert alert) throws SQLException {
        if (alert == null) {
            throw new IllegalArgumentException("Alert cannot be null");
        }

        return alertDAO.save(alert);
    }

    public boolean alertAlreadyExists(int userId, String message)
            throws SQLException {
        return alertDAO.existsByUserIdAndMessage(userId, message);
    }

    public List<Alert> getAlertsForUser(int userId) throws SQLException {
        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        return alertDAO.findByUserId(userId);
    }

    public boolean markAsRead(int alertId, int userId) throws SQLException {
        if (alertId <= 0 || userId <= 0) {
            throw new IllegalArgumentException("Invalid alert or user ID");
        }

        return alertDAO.markAsRead(alertId, userId);
    }
}
