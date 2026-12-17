package com.lending.dao;

import com.lending.config.DBConnection;
import com.lending.model.Disbursement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DisbursementDAO {

    public boolean save(Disbursement disbursement) throws SQLException {

        String sql = """
                INSERT INTO disbursements
                (application_id, amount, transaction_reference)
                VALUES (?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, disbursement.getApplicationId());
            ps.setBigDecimal(2, disbursement.getAmount());
            ps.setString(3, disbursement.getTransactionReference());

            return ps.executeUpdate() > 0;
        }
    }
}