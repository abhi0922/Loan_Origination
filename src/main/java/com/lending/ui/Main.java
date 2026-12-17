
package com.lending.ui;

import com.lending.utility.OverdueReviewUtility;
import com.lending.utility.CoreDataPushUtility;

import javax.swing.SwingUtilities;
import java.io.InputStream;
import java.time.LocalTime;
import java.util.Properties;

public class Main {

    private static OverdueReviewUtility overdueUtility;
    private static CoreDataPushUtility coreBankingUtility;

    public static void main(String[] args) {

        SwingTheme.applyTheme();

        try {
            Properties properties = new Properties();

            try (InputStream input = Main.class
                    .getClassLoader()
                    .getResourceAsStream("application.properties")) {

                if (input == null) {
                    throw new IllegalStateException(
                            "application.properties not found"
                    );
                }

                properties.load(input);
            }

            LocalTime overdueTime = LocalTime.parse(
                    properties.getProperty(
                            "utility.overdue.time", "02:00"
                    )
            );

            int pollingInterval = Integer.parseInt(
                    properties.getProperty(
                            "utility.core-banking.interval-seconds", "60"
                    )
            );

            overdueUtility = new OverdueReviewUtility();
            coreBankingUtility = new CoreDataPushUtility();

            overdueUtility.scheduleDaily(overdueTime);
            coreBankingUtility.startPolling(pollingInterval);

        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
