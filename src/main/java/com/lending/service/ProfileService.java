
package com.lending.service;

import com.lending.dao.CustomerProfileDAO;
import com.lending.model.CustomerProfile;

import java.sql.SQLException;

public class ProfileService {

    private final CustomerProfileDAO profileDAO = new CustomerProfileDAO();
    private final AuditService auditService = new AuditService();

    public boolean saveProfile(CustomerProfile profile) throws SQLException {

        if (profile == null || profile.getUserId() <= 0) {
            throw new IllegalArgumentException("Invalid customer profile");
        }

        boolean success = profileDAO.save(profile);

        if (success) {
            auditService.logActivity(
                    profile.getUserId(),
                    "PROFILE_UPDATED",
                    "Customer profile updated"
            );
        }

        return success;
    }

    public CustomerProfile getProfile(int userId) throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        return profileDAO.findByUserId(userId);
    }

    // Submit customer KYC
    public boolean submitKyc(CustomerProfile profile) throws SQLException {

        if (profile == null || profile.getUserId() <= 0) {
            throw new IllegalArgumentException("Invalid customer profile");
        }

        if (profile.getKycDocumentType() == null
                || profile.getKycDocumentType().trim().isEmpty()) {
            throw new IllegalArgumentException("Select KYC document type.");
        }

        if (profile.getKycDocumentNumber() == null
                || profile.getKycDocumentNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Enter document number.");
        }

        boolean success = profileDAO.saveKyc(profile);

        if (success) {
            auditService.logActivity(
                    profile.getUserId(),
                    "KYC_SUBMITTED",
                    "Customer ID: " + profile.getUserId()
                            + ", Document Type: " + profile.getKycDocumentType()
            );
        }

        return success;
    }
}
