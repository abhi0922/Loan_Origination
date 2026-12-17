
package com.lending.utility;

import com.lending.dao.LoanApplicationDAO;
import com.lending.dao.UtilityRunDAO;
import com.lending.model.Alert;
import com.lending.model.LoanApplication;
import com.lending.service.AlertService;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class OverdueReviewUtility {

    private final LoanApplicationDAO loanDAO = new LoanApplicationDAO();
    private final AlertService alertService = new AlertService();
    private final UtilityRunDAO utilityRunDAO = new UtilityRunDAO();

    private ScheduledExecutorService scheduler;

    // Run the utility manually
    public void runNow() throws SQLException, IOException {
        runUtility();
    }

    // Schedule daily execution at the configured time
    public void scheduleDaily(LocalTime runTime) {

        if (scheduler != null && !scheduler.isShutdown()) {
            return;
        }

        scheduler = Executors.newSingleThreadScheduledExecutor();

        long initialDelay = calculateInitialDelay(runTime);

        scheduler.scheduleAtFixedRate(
                () -> {
                    try {
                        runUtility();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                initialDelay,
                TimeUnit.DAYS.toSeconds(1),
                TimeUnit.SECONDS
        );
    }

    private long calculateInitialDelay(LocalTime runTime) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextRun = LocalDate.now().atTime(runTime);

        if (!nextRun.isAfter(now)) {
            nextRun = nextRun.plusDays(1);
        }

        return Duration.between(now, nextRun).getSeconds();
    }

    private void runUtility() throws SQLException, IOException {

        int processed = 0;
        int alertsCreated = 0;

        try {
            List<LoanApplication> applications =
                    loanDAO.findByStatus("UNDER_REVIEW");

            processed = applications.size();

            LocalDate cutoffDate = LocalDate.now().minusDays(2);

            for (LoanApplication loan : applications) {

                if (loan.getAppliedAt() == null) {
                    continue;
                }

                boolean overdue = loan.getAppliedAt()
                        .toLocalDate()
                        .isBefore(cutoffDate);

                if (overdue) {

                    String message = "REVIEW_OVERDUE: Application ID "
                            + loan.getApplicationId()
                            + " has been pending for more than 2 days.";

                    if (!alertService.alertAlreadyExists(
                            loan.getUserId(), message)) {

                        Alert alert = new Alert();
                        alert.setUserId(loan.getUserId());
                        alert.setMessage(message);
                        alert.setRead(false);

                        if (alertService.createAlert(alert)) {
                            alertsCreated++;
                        }
                    }
                }
            }

            exportPendingReviews(applications, cutoffDate);

            utilityRunDAO.saveRun(
                    "SUCCESS", processed, alertsCreated, null
            );

        } catch (SQLException | IOException e) {

            try {
                utilityRunDAO.saveRun(
                        "FAILED", processed, alertsCreated, e.getMessage()
                );
            } catch (SQLException logError) {
                e.addSuppressed(logError);
            }

            throw e;
        }
    }

    private void exportPendingReviews(
            List<LoanApplication> applications,
            LocalDate cutoffDate
    ) throws IOException {

        String fileName = "pending_reviews_"
                + LocalDate.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd")
        )
                + ".csv";

        Path file = Path.of(fileName);

        try (BufferedWriter writer = Files.newBufferedWriter(
                file, StandardCharsets.UTF_8)) {

            // UTF-8 BOM for Excel
            writer.write('\uFEFF');

            writer.write(
                    "ApplicationID,UserID,LoanType,LoanAmount,"
                            + "TenureMonths,AppliedAt,OverdueFlag"
            );
            writer.newLine();

            for (LoanApplication loan : applications) {

                boolean overdue = loan.getAppliedAt() != null
                        && loan.getAppliedAt().toLocalDate()
                        .isBefore(cutoffDate);

                writer.write(
                        loan.getApplicationId() + ","
                                + loan.getUserId() + ","
                                + csv(loan.getLoanType()) + ","
                                + loan.getLoanAmount() + ","
                                + loan.getTenureMonths() + ","
                                + loan.getAppliedAt() + ","
                                + (overdue ? "Yes" : "No")
                );

                writer.newLine();
            }
        }
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    public void stopScheduler() {
        if (scheduler != null) {
            scheduler.shutdown();
        }
    }
}
