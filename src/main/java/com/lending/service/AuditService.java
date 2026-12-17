
package com.lending.service;

import com.lending.dao.AuditLogDAO;
import com.lending.model.AuditLog;

import java.sql.SQLException;

public class AuditService {

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public boolean logActivity(AuditLog auditLog) throws SQLException {

        if (auditLog == null) {
            throw new IllegalArgumentException("Audit log cannot be null");
        }

        return auditLogDAO.save(auditLog);
    }

    public void logActivity(int userId, String action, String details)
            throws SQLException {

        AuditLog auditLog = new AuditLog();
        auditLog.setUserId(userId);
        auditLog.setAction(action);
        auditLog.setDetails(details);

        auditLogDAO.save(auditLog);
    }
}
