package com.lending.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class EMICalculator {

    public static BigDecimal calculateEMI(
            BigDecimal principal,
            BigDecimal annualRate,
            int months) {

        if (principal == null || annualRate == null
                || principal.signum() <= 0
                || annualRate.signum() < 0 || months <= 0) {
            throw new IllegalArgumentException("Invalid loan details");
        }

        BigDecimal monthlyRate = annualRate
                .divide(BigDecimal.valueOf(1200), MathContext.DECIMAL128);

        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(
                    BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
        }

        double r = monthlyRate.doubleValue();
        double power = Math.pow(1 + r, months);

        double emi = principal.doubleValue()
                * r * power / (power - 1);

        return BigDecimal.valueOf(emi)
                .setScale(2, RoundingMode.HALF_UP);
    }
}