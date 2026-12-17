
package com.lending.utility;

import com.lending.dao.CoreBankingDAO;
import com.lending.dao.UtilityRunDAO;

import java.sql.SQLException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class CoreDataPushUtility {

    private final CoreBankingDAO coreBankingDAO =
            new CoreBankingDAO();

    private final UtilityRunDAO utilityRunDAO =
            new UtilityRunDAO();

    private ScheduledExecutorService scheduler;

    public void runNow() throws SQLException {

        int processed = 0;

        try {
            processed = coreBankingDAO.pushDisbursedLoans();

            utilityRunDAO.saveRun(
                    "SUCCESS", processed, 0, null
            );

        } catch (SQLException e) {

            try {
                utilityRunDAO.saveRun(
                        "FAILED", processed, 0, e.getMessage()
                );
            } catch (SQLException logError) {
                e.addSuppressed(logError);
            }

            throw e;
        }
    }

    public void startPolling(int intervalSeconds) {

        if (intervalSeconds <= 0) {
            throw new IllegalArgumentException(
                    "Polling interval must be positive");
        }

        if (scheduler != null && !scheduler.isShutdown()) {
            return;
        }

        scheduler = Executors.newSingleThreadScheduledExecutor();

        scheduler.scheduleWithFixedDelay(
                () -> {
                    try {
                        runNow();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                0,
                intervalSeconds,
                TimeUnit.SECONDS
        );
    }

    public void stopPolling() {
        if (scheduler != null) {
            scheduler.shutdown();
        }
    }
}
