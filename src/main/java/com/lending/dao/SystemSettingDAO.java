package com.lending.dao;

import com.lending.config.DBConnection;
import com.lending.model.SystemSetting;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SystemSettingDAO {

    public boolean save(SystemSetting setting) throws SQLException {

        String sql = """
                INSERT INTO system_settings (setting_key, setting_value)
                VALUES (?, ?)
                ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, setting.getSettingKey());
            ps.setString(2, setting.getSettingValue());

            return ps.executeUpdate() > 0;
        }
    }
}