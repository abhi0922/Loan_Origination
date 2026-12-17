package com.lending.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class FOIRCalculator {

    public static BigDecimal calculateFOIR(
            BigDecimal monthlyIncome,
            BigDecimal existingEMI,
            BigDecimal newEMI) {

        if (monthlyIncome == null || existingEMI == null
                || newEMI == null
                || monthlyIncome.signum() <= 0
                || existingEMI.signum() < 0
                || newEMI.signum() < 0) {
            throw new IllegalArgumentException("Invalid income or EMI values");
        }

        return existingEMI.add(newEMI)
                .multiply(BigDecimal.valueOf(100))
                .divide(monthlyIncome, 2, RoundingMode.HALF_UP);
    }

    public static boolean isEligible(BigDecimal foir) {
        return foir != null
                && foir.compareTo(BigDecimal.valueOf(50)) <= 0;
    }
}