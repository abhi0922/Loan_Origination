
package com.lending.dao;

import com.lending.config.DBConnection;

import java.io.InputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.sql.Date;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportDAO {

    // Load a particular SQL query from reports.sql
    private String loadQuery(String reportCode) throws SQLException {

        try (InputStream input = getClass()
                .getResourceAsStream("/reports.sql")) {

            if (input == null) {
                throw new SQLException("reports.sql not found in resources");
            }

            String sqlFile = new String(
                    input.readAllBytes(),
                    java.nio.charset.StandardCharsets.UTF_8
            );

            Pattern pattern = Pattern.compile(
                    "(?ms)^-- REPORT\\s+"
                            + Pattern.quote(reportCode)
                            + ":.*?\\R(.*?)(?=^-- REPORT\\s+[1-6][A-Z]?:|\\z)"
            );

            Matcher matcher = pattern.matcher(sqlFile);

            if (!matcher.find()) {
                throw new SQLException(
                        "Report query not found: " + reportCode
                );
            }

            return matcher.group(1).trim();

        } catch (IOException e) {
            throw new SQLException("Unable to read reports.sql", e);
        }
    }

    // Common method to execute parameterised report queries
    private List<Map<String, Object>> executeReport(
            String reportCode,
            Object... parameters) throws SQLException {

        String sql = loadQuery(reportCode);

        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < parameters.length; i++) {
                ps.setObject(i + 1, parameters[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {

                ResultSetMetaData metadata = rs.getMetaData();
                int columnCount = metadata.getColumnCount();

                while (rs.next()) {

                    Map<String, Object> row = new LinkedHashMap<>();

                    for (int i = 1; i <= columnCount; i++) {
                        row.put(
                                metadata.getColumnLabel(i),
                                rs.getObject(i)
                        );
                    }

                    results.add(row);
                }
            }
        }

        return results;
    }

    // REPORT 1: Application Register

    // REPORT 1: Application Register
    public List<Map<String, Object>> getApplicationRegister(
            String product, String status) throws SQLException {

        // Map report filter label to actual database status
        String databaseStatus = status;

        if ("DISBURSEMENT_PENDING".equals(status)) {
            databaseStatus = "DISBURSED";
        }

        return executeReport(
                "1",
                product,
                product,
                databaseStatus,
                databaseStatus
        );
    }


    // REPORT 2A: Product Pipeline
    public List<Map<String, Object>> getProductPipeline()
            throws SQLException {

        return executeReport("2A");
    }

    // REPORT 2B: Branch-wise Product Pipeline
    public List<Map<String, Object>> getBranchProductPipeline()
            throws SQLException {

        return executeReport("2B");
    }

    // REPORT 3A: Daily Disbursements
    public List<Map<String, Object>> getDailyDisbursements(
            Date startDate, Date endDate) throws SQLException {

        return executeReport("3A", startDate, endDate);
    }

    // REPORT 3B: Monthly Disbursements
    public List<Map<String, Object>> getMonthlyDisbursements(
            Date startDate, Date endDate) throws SQLException {

        return executeReport("3B", startDate, endDate);
    }

    // REPORT 3C: Quarterly Disbursements
    public List<Map<String, Object>> getQuarterlyDisbursements(
            Date startDate, Date endDate) throws SQLException {

        return executeReport("3C", startDate, endDate);
    }

    // REPORT 3D: Branch-wise Disbursements
    public List<Map<String, Object>> getBranchWiseDisbursements(
            Date startDate, Date endDate) throws SQLException {

        return executeReport("3D", startDate, endDate);
    }

    // REPORT 4: Overdue Reviews
    public List<Map<String, Object>> getOverdueReviews()
            throws SQLException {

        return executeReport("4");
    }

    // REPORT 5: Customers Without Disbursement
    public List<Map<String, Object>> getCustomersWithoutDisbursement()
            throws SQLException {

        return executeReport("5");
    }

    // REPORT 6: Repeat Applicants
    public List<Map<String, Object>> getRepeatApplicants()
            throws SQLException {

        return executeReport("6");
    }

    // Existing Admin Reports: Status Summary
    public List<Map<String, Object>> getStatusSummary()
            throws SQLException {

        String sql = """
                SELECT status, COUNT(*) AS total
                FROM loan_applications
                GROUP BY status
                ORDER BY status
                """;

        return executeCustomQuery(sql);
    }

    // Existing Admin Reports: Total Disbursed Amount
    public BigDecimal getTotalDisbursedAmount()
            throws SQLException {

        String sql = """
                SELECT COALESCE(SUM(amount), 0) AS total
                FROM disbursements
                """;

        List<Map<String, Object>> rows = executeCustomQuery(sql);

        if (rows.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return (BigDecimal) rows.get(0).get("total");
    }

    private List<Map<String, Object>> executeCustomQuery(String sql)
            throws SQLException {

        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData metadata = rs.getMetaData();
            int columnCount = metadata.getColumnCount();

            while (rs.next()) {

                Map<String, Object> row = new LinkedHashMap<>();

                for (int i = 1; i <= columnCount; i++) {
                    row.put(
                            metadata.getColumnLabel(i),
                            rs.getObject(i)
                    );
                }

                results.add(row);
            }
        }

        return results;
    }
}
