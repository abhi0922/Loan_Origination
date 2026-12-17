package com.lending.service;

import com.lending.dao.SystemSettingDAO;
import com.lending.model.SystemSetting;

import java.sql.SQLException;

public class SystemSettingService {

    private final SystemSettingDAO settingDAO = new SystemSettingDAO();

    public boolean saveSetting(SystemSetting setting) throws SQLException {

        if (setting == null ||
                setting.getSettingKey() == null ||
                setting.getSettingKey().isBlank() ||
                setting.getSettingValue() == null ||
                setting.getSettingValue().isBlank()) {

            throw new IllegalArgumentException("Invalid setting details");
        }

        return settingDAO.save(setting);
    }
}