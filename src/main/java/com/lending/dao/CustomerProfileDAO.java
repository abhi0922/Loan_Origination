
package com.lending.dao;

import com.lending.config.DBConnection;
import com.lending.model.CustomerProfile;

import java.sql.*;

public class CustomerProfileDAO {

    // Save or update normal customer profile
    public boolean save(CustomerProfile profile) throws SQLException {

        String updateSql = """
                UPDATE customer_profiles
                SET date_of_birth = ?, address = ?,
                    annual_income = ?, employment_type = ?
                WHERE user_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(updateSql)) {

            ps.setDate(1, Date.valueOf(profile.getDateOfBirth()));
            ps.setString(2, profile.getAddress());
            ps.setBigDecimal(3, profile.getAnnualIncome());
            ps.setString(4, profile.getEmploymentType());
            ps.setInt(5, profile.getUserId());

            if (ps.executeUpdate() > 0) {
                return true;
            }
        }

        String insertSql = """
                INSERT INTO customer_profiles
                (user_id, date_of_birth, address,
                 annual_income, employment_type)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(insertSql)) {

            ps.setInt(1, profile.getUserId());
            ps.setDate(2, Date.valueOf(profile.getDateOfBirth()));
            ps.setString(3, profile.getAddress());
            ps.setBigDecimal(4, profile.getAnnualIncome());
            ps.setString(5, profile.getEmploymentType());

            return ps.executeUpdate() > 0;
        }
    }

    // Save customer KYC details
    // Allows initial submission or resubmission after rejection.
    public boolean saveKyc(CustomerProfile profile) throws SQLException {

        String sql = """
                UPDATE customer_profiles
                SET kyc_document_type = ?,
                    kyc_document_number = ?,
                    kyc_status = 'PENDING',
                    kyc_verified_by = NULL,
                    kyc_verified_at = NULL
                WHERE user_id = ?
                  AND (kyc_document_number IS NULL
                       OR kyc_status = 'REJECTED')
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, profile.getKycDocumentType());
            ps.setString(2, profile.getKycDocumentNumber());
            ps.setInt(3, profile.getUserId());

            return ps.executeUpdate() > 0;
        }
    }

    // Reviewer verifies or rejects customer KYC
    public boolean updateKycStatus(
            int userId, String status, int reviewerId) throws SQLException {

        if (!"VERIFIED".equals(status) && !"REJECTED".equals(status)) {
            throw new IllegalArgumentException("Invalid KYC status.");
        }

        String sql = """
                UPDATE customer_profiles
                SET kyc_status = ?,
                    kyc_verified_by = ?,
                    kyc_verified_at = CURRENT_TIMESTAMP
                WHERE user_id = ?
                  AND kyc_status = 'PENDING'
                  AND kyc_document_number IS NOT NULL
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);

            if ("VERIFIED".equals(status)) {
                ps.setInt(2, reviewerId);
            } else {
                ps.setNull(2, Types.INTEGER);
            }

            ps.setInt(3, userId);

            return ps.executeUpdate() > 0;
        }
    }

    // Retrieve customer profile and KYC details
    public CustomerProfile findByUserId(int userId) throws SQLException {

        String sql = """
                SELECT * FROM customer_profiles
                WHERE user_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    CustomerProfile profile = new CustomerProfile();

                    profile.setProfileId(rs.getInt("profile_id"));
                    profile.setUserId(rs.getInt("user_id"));

                    Date dob = rs.getDate("date_of_birth");
                    if (dob != null) {
                        profile.setDateOfBirth(dob.toLocalDate());
                    }

                    profile.setAddress(rs.getString("address"));
                    profile.setAnnualIncome(
                            rs.getBigDecimal("annual_income")
                    );
                    profile.setEmploymentType(
                            rs.getString("employment_type")
                    );

                    profile.setKycDocumentType(
                            rs.getString("kyc_document_type")
                    );

                    profile.setKycDocumentNumber(
                            rs.getString("kyc_document_number")
                    );

                    profile.setKycStatus(
                            rs.getString("kyc_status")
                    );

                    int verifiedBy = rs.getInt("kyc_verified_by");
                    profile.setKycVerifiedBy(
                            rs.wasNull() ? null : verifiedBy
                    );

                    Timestamp verifiedAt =
                            rs.getTimestamp("kyc_verified_at");

                    if (verifiedAt != null) {
                        profile.setKycVerifiedAt(
                                verifiedAt.toLocalDateTime()
                        );
                    }

                    return profile;
                }
            }
        }

        return null;
    }
}
